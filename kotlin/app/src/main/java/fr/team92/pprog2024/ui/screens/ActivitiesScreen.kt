package fr.team92.pprog2024.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.team92.pprog2024.api.request.ActivityRequest
import fr.team92.pprog2024.data.entities.Activite
import fr.team92.pprog2024.ui.components.ActivityFormData
import fr.team92.pprog2024.ui.components.ActivityFormDialog
import fr.team92.pprog2024.ui.components.ActivityRow
import fr.team92.pprog2024.viewmodel.bdd.ActiviteViewModel
import fr.team92.pprog2024.viewmodel.bdd.AllergieViewModel
import fr.team92.pprog2024.viewmodel.bdd.LangueViewModel
import fr.team92.pprog2024.viewmodel.bdd.ModeTransportViewModel
import fr.team92.pprog2024.viewmodel.bdd.RegimeViewModel
import fr.team92.pprog2024.viewmodel.bdd.joins.ActiviteAllergiesViewModel
import fr.team92.pprog2024.viewmodel.bdd.joins.ActiviteCreneauxViewModel
import fr.team92.pprog2024.viewmodel.bdd.joins.ActiviteLanguesViewModel
import fr.team92.pprog2024.viewmodel.bdd.joins.ActiviteModesTransportViewModel
import fr.team92.pprog2024.viewmodel.bdd.joins.ActiviteRegimesViewModel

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
    activiteViewModel: ActiviteViewModel = viewModel()
) {
    val activites by activiteViewModel.activites.observeAsState(emptyList())

    val langueVM: LangueViewModel = viewModel()
    val allLangues by langueVM.langues.observeAsState(emptyList())
    val langueMap = allLangues.associate { it.langue_id to it.nom }

    val regimeVM: RegimeViewModel = viewModel()
    val allRegimes by regimeVM.regimes.observeAsState(emptyList())
    val regimeMap = allRegimes.associate { it.regime_id to it.nom }

    val allergieVM: AllergieViewModel = viewModel()
    val allAllergies by allergieVM.allergies.observeAsState(emptyList())
    val allergieMap = allAllergies.associate { it.allergie_id to it.nom }

    val modeVM: ModeTransportViewModel = viewModel()
    val allModes by modeVM.modesTransport.observeAsState(emptyList())
    val modeMap = allModes.associate { it.mode_transport_id to it.nom }

    var showDialog by remember { mutableStateOf(false) }
    var selectedActivite by remember { mutableStateOf<Activite?>(null) }

    var showAllergieDialog by remember { mutableStateOf(false) }
    var showLangueDialog by remember { mutableStateOf(false) }
    var showRegimeDialog by remember { mutableStateOf(false) }
    var showModeTransportDialog by remember { mutableStateOf(false) }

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
                val languesVM: ActiviteLanguesViewModel = viewModel(key = "${activite.activite_id}_langues")
                LaunchedEffect(activite.activite_id) { languesVM.loadLangues(activite.activite_id) }
                val langues by languesVM.langues.observeAsState(emptyList())
                // Correction ici : utiliser langue_id et la map
                val languesList = langues.map { langueMap[it.langue_id] ?: it.langue_id.toString() }

                val regimesVM: ActiviteRegimesViewModel = viewModel(key = "${activite.activite_id}_regimes")
                LaunchedEffect(activite.activite_id) { regimesVM.loadRegimes(activite.activite_id) }
                val regimes by regimesVM.regimes.observeAsState(emptyList())
                val regimesList = regimes.map { regimeMap[it.regime_id] ?: it.regime_id.toString() }

                val allergiesVM: ActiviteAllergiesViewModel = viewModel(key = "${activite.activite_id}_allergies")
                LaunchedEffect(activite.activite_id) { allergiesVM.loadAllergies(activite.activite_id) }
                val allergies by allergiesVM.allergies.observeAsState(emptyList())
                val allergiesList = allergies.map { allergieMap[it.allergie_id] ?: it.allergie_id.toString() }

                val modesVM: ActiviteModesTransportViewModel = viewModel(key = "${activite.activite_id}_modes")
                LaunchedEffect(activite.activite_id) { modesVM.loadModesTransport(activite.activite_id) }
                val modes by modesVM.modesTransport.observeAsState(emptyList())
                val modesList = modes.map { modeMap[it.mode_transport_id] ?: it.mode_transport_id.toString() }

                val creneauxVM: ActiviteCreneauxViewModel = viewModel(key = "${activite.activite_id}_creneaux")
                LaunchedEffect(activite.activite_id) { creneauxVM.loadCreneaux(activite.activite_id) }
                val creneaux by creneauxVM.creneaux.observeAsState(emptyList())
                val creneauxList = creneaux.map { it.jour }

                ActivityRow(
                    activite = activite,
                    langues = languesList,
                    regimes = regimesList,
                    allergies = allergiesList,
                    modesTransport = modesList,
                    creneaux = creneauxList,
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
                val req = ActivityRequest(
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
                if (selectedActivite == null) {
                    // Création
                    activiteViewModel.addActivite(req)
                } else {
                    // Mise à jour
                    activiteViewModel.updateActivite(formData.activite.activite_id, req)
                }
                showDialog = false
            },
            onManageRegimes = { showRegimeDialog = true },
            onManageAllergies = { showAllergieDialog = true },
            onManageLangues = { showLangueDialog = true },
            onManageModesTransport = { showModeTransportDialog = true }
        )
    }

    if (showAllergieDialog) {
        AllergieManagementScreen(
            onDismiss = { showAllergieDialog = false }
        )
    }
    if (showRegimeDialog) {
        RegimeManagementScreen(
            onDismiss = { showRegimeDialog = false }
        )
    }
    if (showLangueDialog) {
        LangueManagementScreen(
            onDismiss = { showLangueDialog = false }
        )
    }
    if (showModeTransportDialog) {
        ModeTransportManagementScreen(
            onDismiss = { showModeTransportDialog = false }
        )
    }
}