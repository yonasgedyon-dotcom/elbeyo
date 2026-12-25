package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.ui.LoopApp
import com.example.ui.LoopViewModel
import com.example.ui.theme.LoopVoid
import com.example.ui.theme.SundriftTheme

class MainActivity : ComponentActivity() {
    private val loopViewModel: LoopViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
        )
        setContent {
            SundriftTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = LoopVoid,
                ) {
                    LoopApp(viewModel = loopViewModel)
                }
            }
        }
    }
}
