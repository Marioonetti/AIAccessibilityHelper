package com.marioonetti.aiaccesibilityhelper.presentation.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marioonetti.aiaccesibilityhelper.data.datasource.FunctionCall
import com.marioonetti.aiaccesibilityhelper.data.datasource.FunctionParser
import com.marioonetti.aiaccesibilityhelper.data.datasource.LlmService
import com.marioonetti.aiaccesibilityhelper.domain.model.ChatMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.component.getScopeId

private const val TAG = "MainViewModel"

class MainViewModel(
    private val llmService: LlmService
) : ViewModel() {

    val messages = mutableStateListOf<ChatMessage>()
    private val _uiState = MutableStateFlow(MainState())
    val uiState: StateFlow<MainState> = _uiState.asStateFlow()
    
    init {
        viewModelScope.launch {
            llmService.initialize()
        }
    }

    fun sendMessage(text: String) {
        messages.add(ChatMessage(text, true))

        viewModelScope.launch {
            try {
                val rawResponse = llmService.generateResponse(text)
                Log.d(TAG, "Raw response: $rawResponse")

                val functionCall = FunctionParser.parseResponse(rawResponse)
                Log.d(TAG, "Parsed function call: $functionCall")

                if (functionCall != null) {
                    handleFunctionCall(functionCall)
                    messages.add(ChatMessage("🛠️ Ejecutando función: ${functionCall.name} con args: ${functionCall.args}", false))
                } else {
                    messages.add(ChatMessage(rawResponse, false))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error occurred: ${e.message}", e)
                messages.add(ChatMessage("Error: ${e.message}", false))
            }
        }
    }

    fun button1Clicked() {
        Log.d(TAG, "Button 1 clicked")
        _uiState.update { _uiState.value.copy(bodyText = "Button 1 clicked") }
    }

    fun button2Clicked() {
        _uiState.update { _uiState.value.copy(bodyText = "Button 2 clicked") }
    }

    fun button3Clicked() {
        _uiState.update { _uiState.value.copy(bodyText = "Button 3 clicked") }
    }

    fun dismissModal() {
        _uiState.value = _uiState.value.copy(showModal = false, modalMessage = "")
    }

    private fun handleFunctionCall(call: FunctionCall) {
        when(call.name) {
            "change_background_color" -> changeBackgroundColor(call.args["color"])
            "open_modal" -> openModal(call.args["message"])
            "click_button" -> clickOnButton(call.args["buttonText"])
        }
    }

    private fun changeBackgroundColor(color: String?) {
        Log.d(TAG, "Changing background color to: $color")
        val color = when (color) {
            "red" -> Color.Red
            "green" -> Color.Green
            "blue" -> Color.Blue
            else -> {
                Log.w(TAG, "Unknown color '$color', defaulting to white")
                Color.White
            }
        }
        _uiState.update { _uiState.value.copy(backgroundColor = color) }

    }

    private fun clickOnButton(buttonText: String?) {
        Log.d(TAG, "Clicking button: $buttonText")
        when (buttonText?.uppercase()) {
            _uiState.value.button1.uppercase() -> button1Clicked()
            _uiState.value.button2.uppercase() -> button2Clicked()
            _uiState.value.button3.uppercase() -> button3Clicked()
            else -> {
                Log.w(TAG, "Unknown button '$buttonText'")
            }
        }
    }

    private fun openModal(message: String?) {
        Log.d(TAG, "Opening modal with message: $message")
        if (!message.isNullOrEmpty()) {
            _uiState.value = _uiState.value.copy(showModal = true, modalMessage = message)
        }
    }
}

data class MainState(
    val backgroundColor: Color = Color.White,
    val showModal: Boolean = false,
    val modalMessage: String = "",
    val fabClicked: Boolean = false,
    val button1: String = "Accept",
    val button2: String = "Navigate",
    val button3: String = "Close",
    val bodyText: String = "",
)
