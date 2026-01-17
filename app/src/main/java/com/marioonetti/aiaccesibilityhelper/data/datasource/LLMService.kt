package com.marioonetti.aiaccesibilityhelper.data.datasource

import android.content.Context
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

// =============================================================================
// FunctionGemma Prompt Format
// =============================================================================
// FunctionGemma requires a specific prompt format with special tokens:
// - <start_function_declaration> / <end_function_declaration> for tool definitions
// - <escape> delimiters for all string values
// - The trigger phrase "You are a model that can do function calling with the following functions"
//
// Function declaration structure:
// declaration:FUNCTION_NAME{
//   description:<escape>...<escape>,
//   parameters:{
//     properties:{
//       PARAM_NAME:{
//         description:<escape>...<escape>,
//         type:<escape>STRING<escape>,
//         enum:[<escape>value1<escape>,<escape>value2<escape>]
//       }
//     },
//     required:[<escape>PARAM_NAME<escape>],
//     type:<escape>OBJECT<escape>
//   }
// }
// =============================================================================

const val BACKGROUND_COLOR_INSTRUCTION = "<start_of_turn>developer\n" +
    "You are a model that can do function calling with the following functions" +
    "<start_function_declaration>" +
        "declaration:change_background_color{" +
            "description:<escape>Changes the app background color to the specified color<escape>," +
            "parameters:{" +
                "properties:{" +
                    "color:{" +
                        "description:<escape>The color name<escape>," +
                        "type:<escape>STRING<escape>," +
                        "enum:[<escape>red<escape>,<escape>green<escape>,<escape>blue<escape>]" +
                    "}" +
                "}," +
                "required:[<escape>color<escape>]," +
                "type:<escape>OBJECT<escape>" +
            "}" +
        "}" +
    "<end_function_declaration>" +
    "<end_of_turn>\n"

const val MODAL_INSTRUCTION = "<start_of_turn>developer\n" +
        "You are a model that can do function calling with the following functions" +
        "<start_function_declaration>" +
            "declaration:open_modal{" +
                "description:<escape>Open a modal window with a message<escape>," +
                "parameters:{" +
                    "properties:{" +
                        "message:{" +
                            "description:<escape>The message inside the modal window<escape>," +
                            "type:<escape>STRING<escape>," +
                        "}" +
                    "}," +
                "required:[<escape>message<escape>]," +
                "type:<escape>OBJECT<escape>" +
                "}" +
            "}" +
        "<end_function_declaration>" +
        "<end_of_turn>\n"

const val CLICK_INSTRUCTION = "<start_of_turn>developer\n" +
        "You are a model that can do function calling with the following functions" +
        "<start_function_declaration>" +
            "declaration:click_button{" +
                "description:<escape>Click on the button with the specified text<escape>," +
                "parameters:{" +
                    "properties:{" +
                        "buttonText:{" +
                            "description:<escape>The text of the button<escape>," +
                            "type:<escape>STRING<escape>," +
                        "}" +
                    "}," +
                "required:[<escape>buttonText<escape>]," +
                "type:<escape>OBJECT<escape>" +
                "}" +
            "}" +
        "<end_function_declaration>" +
        "<end_of_turn>\n"
class LlmService(private val context: Context) {

    private val MODEL_NAME = "functiongemma_q8_ekv1024.task"
    private var llmInference: LlmInference? = null
    private val history = StringBuilder()

    init {
        // Inicializamos el historial con el prompt del sistema
        history.append(BACKGROUND_COLOR_INSTRUCTION+MODAL_INSTRUCTION+CLICK_INSTRUCTION)
    }

    suspend fun initialize() = withContext(Dispatchers.IO) {
        val modelFile = getModelFile(context)

        val options = LlmInference.LlmInferenceOptions.builder()
            .setModelPath(modelFile.absolutePath)
            .setMaxTokens(1024)
            .setMaxTopK(1)
            .build()
        llmInference = LlmInference.createFromOptions(context, options)
    }

    suspend fun generateResponse(userMessage: String): String = withContext(Dispatchers.IO) {
        val userTurn = "<start_of_turn>user\n${userMessage.trim()}<end_of_turn>\n<start_of_turn>model\n"

        val response = llmInference?.generateResponse(history.toString() + userTurn) ?: ""
        val cleanResponse = if (response.contains("<end_function_call>")) {
            response.substringBefore("<end_function_call>") + "<end_function_call>"
        } else {
            response.trim()
        }

        history.append("$cleanResponse<end_of_turn>\n")
        return@withContext cleanResponse
    }

    private fun getModelFile(context: Context): File {
        val file = File(context.filesDir, MODEL_NAME)

        // Si el archivo ya existe y tiene tamaño, no lo copiamos de nuevo (ahorra tiempo)
        // Nota: Si actualizas el modelo en assets, deberás borrar los datos de la app o mejorar esta lógica
        if (file.exists() && file.length() > 0) {
            return file
        }

        context.assets.open(MODEL_NAME).use { inputStream ->
            FileOutputStream(file).use { outputStream ->
                val buffer = ByteArray(4 * 1024)
                var read: Int
                while (inputStream.read(buffer).also { read = it } != -1) {
                    outputStream.write(buffer, 0, read)
                }
                outputStream.flush()
            }
        }
        return file
    }
}