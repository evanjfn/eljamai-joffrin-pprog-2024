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
import fr.team92.pprog2024.data.entities.Activite
import fr.team92.pprog2024.data.entities.joins.*
import fr.team92.pprog2024.ui.components.ActivityFormDialog
import fr.team92.pprog2024.ui.components.ActivityRow
import fr.team92.pprog2024.viewmodel.bdd.ActiviteViewModel
import fr.team92.pprog2024.viewmodel.bdd.AllergieViewModel
import fr.team92.pprog2024.viewmodel.bdd.LangueViewModel
import fr.team92.pprog2024.viewmodel.bdd.ModeTransportViewModel
import fr.team92.pprog2024.viewmodel.bdd.RegimeViewModel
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

    // ViewModels pour les jointures
    val creneauxVM: ActiviteCreneauxViewModel = viewModel()
    val allergiesVM: ActiviteAllergiesViewModel = viewModel()
    val regimesVM: ActiviteRegimesViewModel = viewModel()
    val languesVM: ActiviteLanguesViewModel = viewModel()
    val modesVM: ActiviteModesTransportViewModel = viewModel()

    val allergiesViewModel: AllergieViewModel = viewModel()
    val regimesViewModel: RegimeViewModel = viewModel()
    val languesViewModel: LangueViewModel = viewModel()
    val modesViewModel: ModeTransportViewModel = viewModel()

    // Récupèration des listes
    val allergiesList by viewModel<AllergieViewModel>().allergies.observeAsState(emptyList())
    val langueList by viewModel<LangueViewModel>().langues.observeAsState(emptyList())
    val modesTransportList by viewModel<ModeTransportViewModel>().modesTransport.observeAsState(emptyList())
    val regimeList by viewModel<RegimeViewModel>().regimes.observeAsState(emptyList())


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
            // génère une ligne pour chaque Activite en utilisant activite_id comme clé
            items(
                items = activites,
                key = { it.activite_id }
            ) {
                activite ->
                ActivityRow(
                    activite = activite,
                    onEdit = {
                        selectedActivite = it
                        showDialog = true
                    },
                    onDelete = { activiteViewModel.deleteActivite(it) }
                )
            }
        }
    }

    // On affiche le formulaire si showDialog est vrai
    if (showDialog) {
        ActivityFormDialog(
            activite = selectedActivite,
            onDismiss = { showDialog = false },
            onSave = { formData ->
                if (selectedActivite == null) {
                    activiteViewModel.addActivite(formData.activite) { newId ->
                        formData.creneaux.forEach { jour ->
                            creneauxVM.addCreneau(ActiviteCreneaux(newId.toInt(), jour))
                        }
                        formData.allergies.forEach { allergieId ->
                            allergiesVM.addAllergy(ActiviteAllergies(newId.toInt(), allergieId))
                        }
                        formData.regimes.forEach { regimeId ->
                            regimesVM.addRegime(ActiviteRegimes(newId.toInt(), regimeId))
                        }
                        formData.langues.forEach { langueId ->
                            languesVM.addLangue(ActiviteLangues(newId.toInt(), langueId))
                        }
                        formData.modesTransport.forEach { modeId ->
                            modesVM.addModeTransport(ActiviteModesTransport(newId.toInt(), modeId))
                        }
                    }
                } else {
                    val id = formData.activite.activite_id
                    activiteViewModel.updateActivite(formData.activite)

                    creneauxVM.clearCreneaux(id)
                    allergiesVM.clearAllergies(id)
                    regimesVM.clearRegimes(id)
                    languesVM.clearLangues(id)
                    modesVM.clearModesTransport(id)

                    formData.creneaux.forEach { jour ->
                        creneauxVM.addCreneau(ActiviteCreneaux(id, jour))
                    }
                    formData.allergies.forEach { allergieId ->
                        allergiesVM.addAllergy(ActiviteAllergies(id, allergieId))
                    }
                    formData.regimes.forEach { regimeId ->
                        regimesVM.addRegime(ActiviteRegimes(id, regimeId))
                    }
                    formData.langues.forEach { langueId ->
                        languesVM.addLangue(ActiviteLangues(id, langueId))
                    }
                    formData.modesTransport.forEach { modeId ->
                        modesVM.addModeTransport(ActiviteModesTransport(id, modeId))
                    }
                }

                showDialog = false
            },
            onManageRegimes = onNavigateToRegimeManagement,
            onManageAllergies = onNavigateToAllergieManagement,
            onManageLangues = onNavigateToLangueManagement,
            onManageModesTransport = onNavigateToModeTransportManagement,

            availableAllergies      = allergiesList,
            availableRegimes        = regimeList,
            availableLangues        = langueList,
            availableModesTransport = modesTransportList
        )
    }
}