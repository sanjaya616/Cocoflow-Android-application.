package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.ui.CocoflowApp
import com.example.ui.viewmodel.CocoflowViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: CocoflowViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        lifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_START -> viewModel.onAppForeground()
                    Lifecycle.Event.ON_STOP -> viewModel.onAppBackground()
                    else -> Unit
                }
            },
        )

        setContent {
            CocoflowApp(viewModel = viewModel)
        }
    }
}
