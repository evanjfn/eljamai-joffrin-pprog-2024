package fr.team92.pprog2024.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.team92.pprog2024.data.entities.Participant
import fr.team92.pprog2024.data.entities.joins.ActivitesPassees
import fr.team92.pprog2024.data.entities.joins.ParticipantAllergies
import fr.team92.pprog2024.data.entities.joins.ParticipantDisponibilites
import fr.team92.pprog2024.data.entities.joins.ParticipantIncompatibilites
import fr.team92.pprog2024.data.entities.joins.ParticipantLangues
import fr.team92.pprog2024.data.entities.joins.ParticipantModesTransport
import fr.team92.pprog2024.data.entities.joins.ParticipantPreferences
import fr.team92.pprog2024.data.entities.joins.ParticipantPreferencesAlimentaires
import fr.team92.pprog2024.ui.components.ParticipantFormData
import fr.team92.pprog2024.ui.components.ParticipantFormDialog
import fr.team92.pprog2024.viewmodel.bdd.ActiviteViewModel
import fr.team92.pprog2024.viewmodel.bdd.AllergieViewModel
import fr.team92.pprog2024.viewmodel.bdd.LangueViewModel
import fr.team92.pprog2024.viewmodel.bdd.ModeTransportViewModel
import fr.team92.pprog2024.viewmodel.bdd.ParticipantViewModel
import fr.team92.pprog2024.viewmodel.bdd.RegimeViewModel
import fr.team92.pprog2024.viewmodel.bdd.joins.ActivitesPasseesViewModel
import fr.team92.pprog2024.viewmodel.bdd.joins.ParticipantAllergiesViewModel
import fr.team92.pprog2024.viewmodel.bdd.joins.ParticipantDisponibilitesViewModel
import fr.team92.pprog2024.viewmodel.bdd.joins.ParticipantIncompatibilitesViewModel
import fr.team92.pprog2024.viewmodel.bdd.joins.ParticipantLanguesViewModel
import fr.team92.pprog2024.viewmodel.bdd.joins.ParticipantModesTransportViewModel
import fr.team92.pprog2024.viewmodel.bdd.joins.ParticipantPreferencesAlimentairesViewModel
import fr.team92.pprog2024.viewmodel.bdd.joins.ParticipantPreferencesViewModel

/**
 * Écran principal de gestion des participants.
 *
 * Affiche une liste complète de participants, en convertissant les identifiants
 * des entités associées en noms lisibles à l'aide
 * de maps construites à partir de leurs ViewModel (= des jointures en BDD).
 *
 * @param viewModel Le ParticipantViewModel servant à récupérer la liste des participants
 * @param onNavigateToRegimeManagement Callback pour naviguer vers l'écran de gestion des régimes
 * @param onNavigateToAllergieManagement Callback pour naviguer vers l'écran de gestion des allergies
 * @param onNavigateToLangueManagement Callback pour naviguer vers l'écran de gestion des langues
 * @param onNavigateToModeTransportManagement Callback pour naviguer vers l'écran de gestion des modes de transport
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParticipantManagementScreen(
    viewModel: ParticipantViewModel = viewModel(),
    onNavigateToRegimeManagement: () -> Unit = {},
    onNavigateToAllergieManagement: () -> Unit = {},
    onNavigateToLangueManagement: () -> Unit = {},
    onNavigateToModeTransportManagement: () -> Unit = {}
) {
    // Participants
    val participants by viewModel.participants.observeAsState(emptyList())
    val participantsMap = participants.associate { it.participant_id to it.nom }

    // Activités
    val activiteViewModel: ActiviteViewModel = viewModel()
    val activites by activiteViewModel.activites.observeAsState(emptyList())
    val activitiesMap = activites.associate { it.activite_id to it.nom }

    // Allergies
    val allergieViewModel: AllergieViewModel = viewModel()
    val allergiesList by allergieViewModel.allergies.observeAsState(emptyList())
    val allergieMap = allergiesList.associate { it.allergie_id to it.nom }

    // Langues
    val langueViewModel: LangueViewModel = viewModel()
    val langueList by langueViewModel.langues.observeAsState(emptyList())
    val langueMap = langueList.associate { it.langue_id to it.nom }

    // Modes de transport
    val modeTransportViewModel: ModeTransportViewModel = viewModel()
    val modesTransportList by modeTransportViewModel.modesTransport.observeAsState(emptyList())
    val modeTransportMap = modesTransportList.associate { it.mode_transport_id to it.nom }

    // Régimes alimentaires
    val regimeViewModel: RegimeViewModel = viewModel()
    val regimeList by regimeViewModel.regimes.observeAsState(emptyList())
    val regimeMap = regimeList.associate { it.regime_id to it.nom }

    // Les ViewModel de jointures
    val dispoVM: ParticipantDisponibilitesViewModel = viewModel()
    val incompatibilitesVM: ParticipantIncompatibilitesViewModel = viewModel()
    val preferencesVM: ParticipantPreferencesViewModel = viewModel()
    val prefAlimVM: ParticipantPreferencesAlimentairesViewModel = viewModel()
    val allergiesVM: ParticipantAllergiesViewModel = viewModel()
    val modesTransportVM: ParticipantModesTransportViewModel = viewModel()
    val languesVM: ParticipantLanguesViewModel = viewModel()
    val activitesPasseesVM: ActivitesPasseesViewModel = viewModel()

    // Variables pour le formulaire d'ajout / modif
    var showDialog by remember { mutableStateOf(false) }
    var selectedParticipant by remember { mutableStateOf<Participant?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Gérer les participants") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                selectedParticipant = null
                showDialog = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Ajouter")
            }
        }
    ) { padding ->
        // Affichage de la liste
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(participants) { participant ->
                ParticipantItem(
                    participant = participant,
                    allParticipants = participantsMap,
                    activities = activitiesMap,
                    allergieMap = allergieMap,
                    modeTransportMap = modeTransportMap,
                    langueMap = langueMap,
                    regimeMap = regimeMap,
                    onEdit = { selectedParticipant = it; showDialog = true },
                    onDelete = { viewModel.deleteParticipant(it) }
                )
            }
        }
    }

    // Formulaire d'ajout / modif
    if (showDialog) {
        ParticipantFormDialog(
            participant = selectedParticipant,
            onDismiss = { showDialog = false },
            onSave = { participantData ->
                if (selectedParticipant == null) {
                    var newId = -1
                    viewModel.addParticipant(participantData.participant) { id ->
                        val pid = id.toInt()

                        insertAllJoins(pid, participantData, dispoVM, incompatibilitesVM,
                            preferencesVM, prefAlimVM, allergiesVM, modesTransportVM, languesVM, activitesPasseesVM)
                    }
                } else {
                    val pid = participantData.participant.participant_id
                    viewModel.updateParticipant(participantData.participant)
                    participantData.participant.participant_id

                    deleteAllJoins(pid,
                        dispoVM, incompatibilitesVM, preferencesVM, prefAlimVM, allergiesVM, modesTransportVM, languesVM, activitesPasseesVM)
                    insertAllJoins(pid, participantData, dispoVM, incompatibilitesVM,
                        preferencesVM, prefAlimVM, allergiesVM, modesTransportVM, languesVM, activitesPasseesVM)
                }


                showDialog = false
            },
            onManageRegimes = onNavigateToRegimeManagement,
            onManageAllergies = onNavigateToAllergieManagement,
            onManageLangues = onNavigateToLangueManagement,
            onManageModeTransport = onNavigateToModeTransportManagement,
            availableParticipants = participants,
            availableActivities = activites,
            availableRegimes = regimeList,
            availableAllergies = allergiesList,
            availableModesTransport = modesTransportList,
            availableLangues = langueList
        )
    }
}

private fun insertAllJoins(pid: Int, data: ParticipantFormData, dispoVM: ParticipantDisponibilitesViewModel, incompatibilitesVM: ParticipantIncompatibilitesViewModel,
                           preferencesVM: ParticipantPreferencesViewModel, prefAlimVM: ParticipantPreferencesAlimentairesViewModel,
                           allergiesVM: ParticipantAllergiesViewModel, modesTransportVM: ParticipantModesTransportViewModel,
                           languesVM: ParticipantLanguesViewModel, activitesPasseesVM: ActivitesPasseesViewModel) {
    data.disponibilites.forEach {
        dispoVM.addDisponibilite(ParticipantDisponibilites(pid, it))
    }
    data.incompatibilites.forEach {
        incompatibilitesVM.addIncompatibilite(ParticipantIncompatibilites(pid, it))
    }
    data.preferences.forEach {
        preferencesVM.addPreference(ParticipantPreferences(pid, it))
    }
    data.preferencesAlimentaires.forEach {
        prefAlimVM.addPreferenceAlimentaire(ParticipantPreferencesAlimentaires(pid, it))
    }
    data.allergies.forEach {
        allergiesVM.addAllergy(ParticipantAllergies(pid, it))
    }
    data.modesTransport.forEach {
        modesTransportVM.addModeTransport(ParticipantModesTransport(pid, it))
    }
    data.langues.forEach {
        languesVM.addLangue(ParticipantLangues(pid, it))
    }
    data.activitesPassees.forEach {
        activitesPasseesVM.addActivitePassee(ActivitesPassees(pid, it))
    }
}

private fun deleteAllJoins(pid: Int,
                           dispoVM: ParticipantDisponibilitesViewModel, incompatibilitesVM: ParticipantIncompatibilitesViewModel,
                           preferencesVM: ParticipantPreferencesViewModel, prefAlimVM: ParticipantPreferencesAlimentairesViewModel,
                           allergiesVM: ParticipantAllergiesViewModel, modesTransportVM: ParticipantModesTransportViewModel,
                           languesVM: ParticipantLanguesViewModel, activitesPasseesVM: ActivitesPasseesViewModel) {
    dispoVM.clearDisponibilites(pid)
    incompatibilitesVM.clearIncompatibilites(pid)
    preferencesVM.clearPreferences(pid)
    prefAlimVM.clearPreferencesAlimentaires(pid)
    allergiesVM.clearAllergies(pid)
    modesTransportVM.clearModesTransport(pid)
    languesVM.clearLangues(pid)
    activitesPasseesVM.clearActivitesPassees(pid)
}


/**
 * Affiche les détails d'un participant.
 *
 * Pour chaque participant, récupère les informations complémentaires via
 * les ViewModel respectifs et les affiche en convertissant les id en noms
 *
 * @param participant Le participant à afficher.
 * @param allParticipants Map pour convertir un id de participant en nom (pour les incompatibilités)
 * @param activities Map pour convertir l'id d'une activité en nom (pour les préférences et activités passées)
 * @param allergieMap Map pour convertir l'id d'une allergie en nom
 * @param modeTransportMap Map pour convertir l'id d'un mode de transport en nom
 * @param langueMap Map pour convertir l'id d'une langue en nom
 * @param regimeMap Map pour convertir l'id d'un régime alimentaire en nom
 * @param onEdit Callback pour la modification du participant
 * @param onDelete Callback pour la suppression du participant
 */
@Composable
fun ParticipantItem(
    participant: Participant,
    allParticipants: Map<Int, String>,
    activities: Map<Int, String>,
    allergieMap: Map<Int, String>,
    modeTransportMap: Map<Int, String>,
    langueMap: Map<Int, String>,
    regimeMap: Map<Int, String>,
    onEdit: (Participant) -> Unit,
    onDelete: (Participant) -> Unit
) {
    // Disponibilités
    val dispoVM: ParticipantDisponibilitesViewModel =
        viewModel(key = "${participant.participant_id}_dispo")
    LaunchedEffect(participant.participant_id) { dispoVM.loadDisponibilites(participant.participant_id) }
    val disponibilites by dispoVM.disponibilites.observeAsState(emptyList())
    val disponibilitesText = if (disponibilites.isEmpty()) "N/A"
    else disponibilites.joinToString(", ") { it.jour.name }

    // Incompatibilités
    val incompatibilitesVM: ParticipantIncompatibilitesViewModel =
        viewModel(key = "${participant.participant_id}_incompat")
    LaunchedEffect(participant.participant_id) { incompatibilitesVM.loadIncompatibilites(participant.participant_id) }
    val incompatibilites by incompatibilitesVM.incompatibilites.observeAsState(emptyList())
    val incompatibilitesText = if (incompatibilites.isEmpty()) "N/A"
    else incompatibilites.joinToString(", ") { allParticipants[it.p2_id] ?: it.p2_id.toString() }

    // Préférences d'activités
    val preferencesVM: ParticipantPreferencesViewModel =
        viewModel(key = "${participant.participant_id}_pref")
    LaunchedEffect(participant.participant_id) { preferencesVM.loadPreferences(participant.participant_id) }
    val preferences by preferencesVM.preferences.observeAsState(emptyList())
    val preferencesText = if (preferences.isEmpty()) "N/A"
    else preferences.joinToString(", ") { activities[it.activite_id] ?: it.activite_id.toString() }

    // Régimes alimentaires
    val prefAlimVM: ParticipantPreferencesAlimentairesViewModel =
        viewModel(key = "${participant.participant_id}_prefAlim")
    LaunchedEffect(participant.participant_id) { prefAlimVM.loadPreferencesAlimentaires(participant.participant_id) }
    val prefAlim by prefAlimVM.preferencesAlimentaires.observeAsState(emptyList())
    val prefAlimText = if (prefAlim.isEmpty()) "N/A"
    else prefAlim.joinToString(", ") { regimeMap[it.regime_id] ?: it.regime_id.toString() }

    // Allergies
    val allergiesVM: ParticipantAllergiesViewModel =
        viewModel(key = "${participant.participant_id}_allergy")
    LaunchedEffect(participant.participant_id) { allergiesVM.loadAllergies(participant.participant_id) }
    val allergies by allergiesVM.allergies.observeAsState(emptyList())
    val allergiesText = if (allergies.isEmpty()) "N/A"
    else allergies.joinToString(", ") { allergieMap[it.allergie_id] ?: it.allergie_id.toString() }

    // Modes de transport
    val modesTransportVM: ParticipantModesTransportViewModel =
        viewModel(key = "${participant.participant_id}_modes")
    LaunchedEffect(participant.participant_id) { modesTransportVM.loadModesTransport(participant.participant_id) }
    val modesTransport by modesTransportVM.modesTransport.observeAsState(emptyList())
    val modesTransportText = if (modesTransport.isEmpty()) "N/A"
    else modesTransport.joinToString(", ") {
        modeTransportMap[it.mode_transport_id] ?: it.mode_transport_id.toString()
    }

    // Langues parlées
    val languesVM: ParticipantLanguesViewModel =
        viewModel(key = "${participant.participant_id}_langues")
    LaunchedEffect(participant.participant_id) { languesVM.loadLangues(participant.participant_id) }
    val langues by languesVM.langues.observeAsState(emptyList())
    val languesText = if (langues.isEmpty()) "N/A"
    else langues.joinToString(", ") { langueMap[it.langue_id] ?: it.langue_id.toString() }

    // Activités faites dans la sem.
    val activitesPasseesVM: ActivitesPasseesViewModel =
        viewModel(key = "${participant.participant_id}_activitesPassees")
    LaunchedEffect(participant.participant_id) { activitesPasseesVM.loadActivitesPassees(participant.participant_id) }
    val activitesPassees by activitesPasseesVM.activitesPassees.observeAsState(emptyList())
    val activitesPasseesText = if (activitesPassees.isEmpty()) "N/A"
    else activitesPassees.joinToString(", ") {
        activities[it.activite_id] ?: it.activite_id.toString()
    }

    // On affiche toutes les infos
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(participant.nom, style = MaterialTheme.typography.titleMedium)
                Row {
                    IconButton(onClick = { onEdit(participant) }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Modifier")
                    }
                    IconButton(onClick = { onDelete(participant) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Supprimer")
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text("Budget : ${participant.budget}")
            Text("Distance max (km) : ${participant.distance}")
            Text("Temps libre (heures) : ${participant.temps_libre}")
            Text("Âge : ${participant.age}")
            Text("Niveau d'énergie : ${participant.niveau_energie.name}")
            Spacer(Modifier.height(4.dp))
            Text("Disponibilités : $disponibilitesText")
            Text("Incompatibilités : $incompatibilitesText")
            Text("Préférences : $preferencesText")
            Text("Préférences alimentaires : $prefAlimText")
            Text("Allergies : $allergiesText")
            Text("Modes de transport : $modesTransportText")
            Text("Langues parlées : $languesText")
            Text("Activités passées : $activitesPasseesText")
            Text("Participation max par semaine : ${participant.participation_max_semaine}")
        }
    }
}