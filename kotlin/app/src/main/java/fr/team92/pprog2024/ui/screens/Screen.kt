package fr.team92.pprog2024.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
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
    data object Persons : Screen("persons", "Personnes", { Icon(Icons.Filled.Person, contentDescription = "Personnes") })
    data object Activities : Screen("activities", "Activités", { Icon(Icons.Filled.DateRange, contentDescription = "Activités") })
}