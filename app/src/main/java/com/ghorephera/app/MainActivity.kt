package com.ghorephera.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.ghorephera.app.ui.navigation.GhorePheraNavHost
import com.ghorephera.app.ui.theme.GhorePheraTheme
import com.ghorephera.app.ui.theme.GpBackground
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            GhorePheraTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = GpBackground) {
                    GhorePheraNavHost()
                }
            }
        }
    }
}
