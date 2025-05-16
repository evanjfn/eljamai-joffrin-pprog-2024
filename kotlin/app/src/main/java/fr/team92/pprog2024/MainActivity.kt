package fr.team92.pprog2024

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.activity.viewModels
import fr.team92.pprog2024.ui.screens.MainScreen
import fr.team92.pprog2024.viewmodel.ConsoleViewModel

/**
 * Point d'entrée de l'application                              
 */
class MainActivity : ComponentActivity() {

    private val consoleViewModel by viewModels<ConsoleViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MainScreen(consoleViewModel.messages)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        consoleViewModel.saveMessages()
    }
}