package com.smartutilityhub.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartutilityhub.app.ui.navigation.SmartUtilityNavHost
import com.smartutilityhub.app.ui.theme.SmartUtilityHubTheme
import com.smartutilityhub.app.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as SmartUtilityHubApp
        val repository = app.repository

        setContent {
            val mainViewModel: MainViewModel = viewModel(
                factory = MainViewModel.Factory(repository)
            )
            val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()

            SmartUtilityHubTheme(
                themeMode = preferences.themeMode,
                dynamicColor = preferences.dynamicColor
            ) {
                SmartUtilityNavHost(
                    repository = repository,
                    mainViewModel = mainViewModel,
                    preferences = preferences
                )
            }
        }
    }
}
