package com.marioonetti.aiaccesibilityhelper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.marioonetti.aiaccesibilityhelper.di.appModule
import com.marioonetti.aiaccesibilityhelper.presentation.screen.MainScreen
import com.marioonetti.aiaccesibilityhelper.ui.theme.AIAccesibilityHelperTheme
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        startKoin {
            androidContext(this@MainActivity)
            modules(appModule)
        }
        
        enableEdgeToEdge()
        setContent {
            AIAccesibilityHelperTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
                    MainScreen(padding)
                }
            }
        }
    }
}