package com.ariseos.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.ariseos.app.ui.AriseApp
import com.ariseos.app.ui.AriseViewModel
import com.ariseos.app.ui.theme.AriseTheme

class MainActivity : ComponentActivity() {

    private val viewModel: AriseViewModel by viewModels {
        AriseViewModel.Factory((application as AriseApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#0A0A0A")),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#0A0A0A"))
        )
        setContent {
            AriseTheme {
                AriseApp(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshToday()
    }
}
