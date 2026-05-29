package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppNavigationContent
import com.example.ui.AppScreen
import com.example.ui.FinanceViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Instantiate the central state viewmodel
                val viewModel: FinanceViewModel = viewModel()
                
                // Track selected bottom navigation tab
                var currentScreen by remember { mutableStateOf(AppScreen.Dashboard) }

                AppNavigationContent(
                    viewModel = viewModel,
                    currentScreen = currentScreen,
                    onTabSelected = { currentScreen = it }
                )
            }
        }
    }
}
