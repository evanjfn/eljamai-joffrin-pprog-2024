package fr.team92.pprog2024.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.team92.pprog2024.api.request.CreateActivityRequest
import fr.team92.pprog2024.data.entities.Activite
import fr.team92.pprog2024.data.entities.enums.JourSemaine
import fr.team92.pprog2024.data.entities.joins.*
import fr.team92.pprog2024.ui.components.ActivityFormData
import fr.team92.pprog2024.ui.components.ActivityFormDialog
import fr.team92.pprog2024.ui.components.ActivityRow
import fr.team92.pprog2024.viewmodel.bdd.ActiviteViewModel
import fr.team92.pprog2024.viewmodel.bdd.joins.*

/**
 * Écran principal de gestion des activités.
 *
 * Affiche la liste des activités existantes et un bouton pour en ajouter
 * ou modifier
 *
 * @param activiteViewModel ViewModel servant à recuperer la liste des activités
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivitiesScreen(
    activiteViewModel: ActiviteViewModel = viewModel(),
    onNavigateToRegimeManagement: () -> Unit = {},
    onNavigateToAllergieManagement: () -> Unit = {},
    onNavigateToLangueManagement: () -> Unit = {},
    onNavigateToModeTransportManagement: () -> Unit = {}
) {
    val activites by activiteViewModel.activites.observeAsState(emptyList())

    var showDialog by remember { mutableStateOf(false) }
    var selectedActivite by remember { mutableStateOf<Activite?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Gérer les activités") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                selectedActivite = null
                showDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter une activité")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(
                items = activites,
                key = { it.activite_id }
            ) { activite ->
                ActivityRow(
                    activite = activite,
                    onEdit = {
                        selectedActivite = activite
                        showDialog = true
                    },
                    onDelete = {
                        activiteViewModel.deleteActivite(activite.activite_id)
                    }
                )
            }
        }
    }

    if (showDialog) {
        ActivityFormDialog(
            activite = selectedActivite,
            onDismiss = { showDialog = false },
            onSave = { formData: ActivityFormData ->
                if (selectedActivite == null) {
                    // Création
                    val req = CreateActivityRequest(
                        nom = formData.activite.nom,
                        prix = formData.activite.prix,
                        priorite = formData.activite.priorite,
                        duree = formData.activite.duree,
                        intensite = formData.activite.intensite.name.lowercase(),
                        lieu = formData.activite.lieu.name.lowercase(),
                        energie_min = formData.activite.energie_min.name.lowercase(),
                        distance_moyenne = formData.activite.distance_moyenne,
                        participation_max_pers = formData.activite.participation_max_pers,
                        age_min = formData.activite.age_min,
                        langues = formData.langues,
                        regimes = formData.regimes,
                        allergies = formData.allergies,
                        modes_transport = formData.modesTransport,
                        creneaux = formData.creneaux.map { it.name.lowercase() }
                    )
                    activiteViewModel.addActivite(req)
                } else {
                    // Mise à jour
                    activiteViewModel.updateActivite(formData.activite)
                }
                showDialog = false
            },
            onManageRegimes = onNavigateToRegimeManagement,
            onManageAllergies = onNavigateToAllergieManagement,
            onManageLangues = onNavigateToLangueManagement,
            onManageModesTransport = onNavigateToModeTransportManagement
        )
    }
}