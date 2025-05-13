package fr.team92.pprog2024.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable

/**
 * Représente un écran de l'application
 * @param route Route de l'écran
 * @param label Label de l'écran
 * @param icon Icone de l'écran
 */
sealed class Screen(val route: String, val label: String, val icon: @Composable () -> Unit) {
    data object Console : Screen("console", "Console", { Icon(Icons.Filled.Edit, contentDescription = "Console") })
    data object Participants : Screen("participants", "Participants", { Icon(Icons.Filled.Person, contentDescription = "Participants") })
    data object Allergies : Screen("allergies", "Allergies", { Icon(Icons.Filled.Edit, contentDescription = "Allergies") })
    data object Regimes : Screen("regimes", "Régimes", { Icon(Icons.Filled.Edit, contentDescription = "Régimes") })
    data object Langues : Screen("langues", "Langues", { Icon(Icons.Filled.Edit, contentDescription = "Langues") })
    data object ModesTransport : Screen("modes_transport", "Modes de transport", { Icon(Icons.Filled.Edit, contentDescription = "Modes de transport") })
    data object Activities : Screen("activities", "Activités", { Icon(Icons.Filled.DateRange, contentDescription = "Activités") })
    data object Recommendation : Screen("recommendation", "Recommandé", { Icon(Icons.Filled.Star, contentDescription = "Recommandé") }
    )
}