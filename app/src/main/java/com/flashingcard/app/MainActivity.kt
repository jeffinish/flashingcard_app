package com.flashingcard.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import com.flashingcard.app.ui.navigation.AppNavHost
import com.flashingcard.app.ui.theme.FlashingCardTheme
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as FlashingCardApp
        setContent {
            FlashingCardTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavHost(repository = app.repository)
                }
            }
        }
    }
}
