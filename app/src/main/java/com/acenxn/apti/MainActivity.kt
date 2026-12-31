package com.acenxn.apti

import android.os.Bundle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.acenxn.apti.ui.AptiViewModel
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.acenxn.apti.ui.navigation.AptiApp
import com.acenxn.apti.ui.theme.AptiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as AptiApplication).container
        setContent {
            AptiTheme {
                AptiApp(viewModel {
                    AptiViewModel(container.content, container.progress,
                        application.getSharedPreferences("learning", MODE_PRIVATE))
                })
            }
        }
    }
}
