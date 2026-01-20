package com.marioonetti.aiaccesibilityhelper.presentation.screen

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marioonetti.aiaccesibilityhelper.presentation.components.ActionButton
import com.marioonetti.aiaccesibilityhelper.presentation.components.ActionButtonsRow
import com.marioonetti.aiaccesibilityhelper.presentation.components.AnimatedFabWithInput
import com.marioonetti.aiaccesibilityhelper.presentation.components.MessageModal
import com.marioonetti.aiaccesibilityhelper.presentation.components.TitleHeader
import com.marioonetti.aiaccesibilityhelper.presentation.viewmodel.MainViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun MainScreen(
    padding: PaddingValues,
    viewModel: MainViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    if (state.showModal) {
        MessageModal( state.modalMessage) { viewModel.dismissModal() }
    }

    Box(
        modifier = Modifier
            .background(state.backgroundColor)
            .fillMaxSize()
            .padding(padding)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            TitleHeader(
                title = "AI Accessibility Helper",
                modifier = Modifier.padding(top = 32.dp)
            )
            Box(
                contentAlignment = Alignment.Center
            ) {
                ActionButtonsRow(
                    buttons = listOf(
                        ActionButton(state.button1) {
                            viewModel.button1Clicked()
                        },
                        ActionButton(state.button2) {
                            viewModel.button2Clicked()
                        },
                        ActionButton(state.button3) {
                            viewModel.button3Clicked()
                        }
                    )
                )
            }

            if (state.bodyText.isNotBlank()){
                Spacer(modifier = Modifier.height(20.dp))
                Text(state.bodyText)
            }
        }

        AnimatedFabWithInput(
            onSendMessage = { viewModel.sendMessage(it) },
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MainScreenPreview() {
    MaterialTheme {
        MainScreen(
            padding = PaddingValues(0.dp),
        )
    }
}