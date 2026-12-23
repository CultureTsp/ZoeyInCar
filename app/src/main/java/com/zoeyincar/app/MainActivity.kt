package com.zoeyincar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zoeyincar.app.ui.screen.ZoeyMainScreen
import com.zoeyincar.app.ui.theme.ZoeyInCarTheme
import com.zoeyincar.app.ui.viewmodel.ZoeyViewModel
import com.zoeyincar.app.ui.viewmodel.ZoeyViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as ZoeyApplication

        setContent {
            ZoeyInCarTheme {
                val viewModel: ZoeyViewModel = viewModel(
                    factory = ZoeyViewModelFactory(app.playlistRepository)
                )
                ZoeyMainScreen(viewModel = viewModel)
            }
        }
    }
}
