package com.marioonetti.aiaccesibilityhelper.data.datasource

data class FunctionCall(val name: String, val args: Map<String, String>)

object FunctionParser {

    fun parseResponse(response: String): FunctionCall? {
        // Detectar si el modelo quiere llamar a una función
        if (!response.contains("<start_function_call>")) return null

        // First extract the content between <start_function_call> and <end_function_call>
        val functionCallContent = response
            .substringAfter("<start_function_call>")
            .substringBefore("<end_function_call>")
            .trim()

        // Now parse: call:function_name{arguments}
        val pattern = "call:([^{]+)\\{([^}]*)\\}".toRegex()
        val match = pattern.find(functionCallContent) ?: return null

        var funcName = match.groupValues[1].trim()
        val argsRaw = match.groupValues[2].trim()

        // Manejo de nombre vacío
        if (funcName.isEmpty()) {
            funcName = "change_background_color" // Nombre por defecto
        }

        val argsMap = mutableMapOf<String, String>()

        // Limpieza de argumentos mejorada
        // Quitamos los tags <escape> y manejamos casos malformados
        val cleanContent = argsRaw.replace("<escape>", "").replace("}", "")

        // Dividimos por comas y luego por ":" para sacar llave-valor
        cleanContent.split(",").forEach { part ->
            val pair = part.split(":")
            if (pair.size >= 2) {
                val key = pair[0].trim()
                val value = pair[1].trim()

                argsMap[key] = value
            }
        }

        return FunctionCall(funcName, argsMap)
    }
}