package fr.team92.pprog2024.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

@Composable
fun MainScreen(messages: MutableList<String>) {
    val navController = rememberNavController()
    // Seuls les trois onglets principaux dans la barre de navigation
    val bottomScreens = listOf(Screen.Console, Screen.Participants, Screen.Activities, Screen.Recommendation)
    Scaffold(
        bottomBar = {
            NavigationBar {
                val currentRoute = currentRoute(navController)
                bottomScreens.forEach { screen ->
                    NavigationBarItem(
                        icon = { screen.icon() },
                        label = { Text(screen.label) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.startDestinationRoute!!) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Console.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Console.route) { ConsoleScreen(messages) }
            composable(Screen.Participants.route) {
                ParticipantManagementScreen(
                    onNavigateToRegimeManagement = { navController.navigate(Screen.Regimes.route) },
                    onNavigateToAllergieManagement = { navController.navigate(Screen.Allergies.route) },
                    onNavigateToLangueManagement = { navController.navigate(Screen.Langues.route) },
                    onNavigateToModeTransportManagement = { navController.navigate(Screen.ModesTransport.route) }
                )
            }
            composable(Screen.Activities.route) {
                ActivitiesScreen(
                    onNavigateToRegimeManagement = { navController.navigate(Screen.Regimes.route) },
                    onNavigateToAllergieManagement = { navController.navigate(Screen.Allergies.route) },
                    onNavigateToLangueManagement = { navController.navigate(Screen.Langues.route) },
                    onNavigateToModeTransportManagement = { navController.navigate(Screen.ModesTransport.route) }
                )
            }
            composable(Screen.Recommendation.route) {RecommendationScreen()}

            // Écrans non affichés mais accessibles par navigation
            composable(Screen.Allergies.route) { AllergieManagementScreen() }
            composable(Screen.Regimes.route) { RegimeManagementScreen() }
            composable(Screen.Langues.route) { LangueManagementScreen() }
            composable(Screen.ModesTransport.route) { ModeTransportManagementScreen() }
        }
    }
}

@Composable
fun currentRoute(navController: NavHostController): String? {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    return navBackStackEntry?.destination?.route
}