package fr.team92.pprog2024.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.team92.pprog2024.data.entities.Activite
import fr.team92.pprog2024.data.entities.Allergie
import fr.team92.pprog2024.data.entities.Langue
import fr.team92.pprog2024.data.entities.ModeTransport
import fr.team92.pprog2024.data.entities.Participant
import fr.team92.pprog2024.data.entities.Regime
import fr.team92.pprog2024.data.entities.enums.JourSemaine
import fr.team92.pprog2024.data.entities.enums.NiveauEnergie

/**
 * Data class regroupant les données du formulaire pour un participant et ses jointures
 *
 * @param participant L'entité Participant avec ses champs de base
 * @param disponibilites Liste des jours sélectionnés (Disponibilités)
 * @param incompatibilites Liste des identifiants de participants incompatibles
 * @param preferences Liste des identifiants d'activités préférées
 * @param preferencesAlimentaires Liste des identifiants de régimes alimentaires sélectionnés
 * @param allergies Liste des identifiants d'allergies sélectionnées
 * @param modesTransport Liste des identifiants de moyens de transport sélectionnés
 * @param langues Liste des identifiants de langues parlées sélectionnées
 * @param activitesPassees Liste des identifiants d'activités passées
 */
data class ParticipantFormData(
    val participant: Participant,
    val disponibilites: List<JourSemaine>,
    val incompatibilites: List<Int>,
    val preferences: List<Int>,
    val preferencesAlimentaires: List<Int>,
    val allergies: List<Int>,
    val modesTransport: List<Int>,
    val langues: List<Int>,
    val activitesPassees: List<Int>
)

/**
 * Composable affichant un dialog permettant d'ajouter ou de modifier un participant ainsi que
 * de gérer les jointures associées.
 *
 * Pour les jointures, on a des listes de sélection par cases à cocher.
 * Pour les régimes, allergies, modes de transport, langues, il y a un bouton
 * "Gérer" pour naviguer vers un écran dédié.
 *
 * @param participant Le participant à modifier (ou null pour ajouter)
 * @param onDismiss Callback appelé lors de l'annulation
 * @param onSave Callback appelé lors de l'enregistrement, recevant un ParticipantFormData regroupant
 *               l'entité participant et les sélections jointes
 * @param onManageRegimes Callback pour naviguer vers l'écran de gestion des régimes
 * @param onManageAllergies Callback pour naviguer vers l'écran de gestion des allergies
 * @param onManageLangues Callback pour naviguer vers l'écran de gestion des langues
 * @param onManageModeTransport Callback pour naviguer vers l'écran de gestion des moyens de transport
 * @param availableParticipants Liste de tous les participants disponibles (pour la sélection des incompatibilités)
 * @param availableActivities Liste des activités disponibles (pour les préférences et activités passées)
 * @param availableRegimes Liste des régimes disponibles
 * @param availableAllergies Liste des allergies disponibles
 * @param availableModesTransport Liste des moyens de transport disponibles
 * @param availableLangues Liste des langues disponibles
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParticipantFormDialog(
    participant: Participant?,
    initialDisponibilites: List<JourSemaine> = emptyList(),
    initialIncompatibilites: List<Int>     = emptyList(),
    initialPreferences: List<Int>          = emptyList(),
    initialPrefAlim: List<Int>             = emptyList(),
    initialAllergies: List<Int>            = emptyList(),
    initialModesTransport: List<Int>       = emptyList(),
    initialLangues: List<Int>              = emptyList(),
    initialActivitesPassees: List<Int>     = emptyList(),
    onDismiss: () -> Unit,
    onSave: (ParticipantFormData) -> Unit,
    onManageRegimes: () -> Unit = {},
    onManageAllergies: () -> Unit = {},
    onManageLangues: () -> Unit = {},
    onManageModeTransport: () -> Unit = {},
    availableParticipants: List<Participant>,
    availableActivities: List<Activite>,
    availableRegimes: List<Regime>,
    availableAllergies: List<Allergie>,
    availableModesTransport: List<ModeTransport>,
    availableLangues: List<Langue>
) {
    // Champs de base pour le participant
    var nom by rememberSaveable { mutableStateOf(participant?.nom ?: "") }
    var budgetText by rememberSaveable { mutableStateOf(participant?.budget?.toString() ?: "") }
    var distanceText by rememberSaveable { mutableStateOf(participant?.distance?.toString() ?: "") }
    var tempsLibreText by rememberSaveable { mutableStateOf(participant?.temps_libre?.toString() ?: "") }
    var ageText by rememberSaveable { mutableStateOf(participant?.age?.toString() ?: "") }
    var participationMaxText by rememberSaveable { mutableStateOf(participant?.participation_max_semaine?.toString()
        ?: "") }
    var selectedNiveauEnergie by rememberSaveable { mutableStateOf(participant?.niveau_energie ?: NiveauEnergie.moyen) }

    // Sélections pour les jointures
    // On utilise des listSaver pour garder les listes de sélection quand on retourne l'écran etc
    val allJours = JourSemaine.entries
    val selectedDisponibilites = rememberSaveable(saver = listSaver(
        save = { stateList -> stateList.toList() },
        restore = { restored -> mutableStateListOf(*restored.toTypedArray()) }
    )) { mutableStateListOf<JourSemaine>(*initialDisponibilites.toTypedArray()) }

    val selectedIncompatibilites = rememberSaveable(saver = listSaver(
        save = { it.toList() },
        restore = { mutableStateListOf(*it.toTypedArray()) }
    )) { mutableStateListOf<Int>(*initialIncompatibilites.toTypedArray()) }

    val selectedPreferences = rememberSaveable(saver = listSaver(
        save = { it.toList() },
        restore = { mutableStateListOf(*it.toTypedArray()) }
    )) { mutableStateListOf<Int>(*initialPreferences.toTypedArray()) }

    val selectedPrefAlim = rememberSaveable(saver = listSaver(
        save = { it.toList() },
        restore = { mutableStateListOf(*it.toTypedArray()) }
    )) { mutableStateListOf<Int>(*initialPrefAlim.toTypedArray()) }

    val selectedAllergies = rememberSaveable(saver = listSaver(
        save = { it.toList() },
        restore = { mutableStateListOf(*it.toTypedArray()) }
    )) { mutableStateListOf<Int>(*initialAllergies.toTypedArray()) }

    val selectedModesTransport = rememberSaveable(saver = listSaver(
        save = { it.toList() },
        restore = { mutableStateListOf(*it.toTypedArray()) }
    )) { mutableStateListOf<Int>(*initialModesTransport.toTypedArray()) }

    val selectedLangues = rememberSaveable(saver = listSaver(
        save = { it.toList() },
        restore = { mutableStateListOf(*it.toTypedArray()) }
    )) { mutableStateListOf<Int>(*initialLangues.toTypedArray()) }

    val selectedActivitesPassees = rememberSaveable(saver = listSaver(
        save = { it.toList() },
        restore = { mutableStateListOf(*it.toTypedArray()) }
    )) { mutableStateListOf<Int>(*initialActivitesPassees.toTypedArray()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (participant == null) "Ajouter un participant" else "Modifier un participant") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(8.dp)
            ) {
                OutlinedTextField(
                    value = nom,
                    onValueChange = { nom = it },
                    label = { Text("Nom") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { budgetText = it },
                    label = { Text("Budget") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = distanceText,
                    onValueChange = { distanceText = it },
                    label = { Text("Distance max (km)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tempsLibreText,
                    onValueChange = { tempsLibreText = it },
                    label = { Text("Temps libre (heures)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it },
                    label = { Text("Âge") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = participationMaxText,
                    onValueChange = { participationMaxText = it },
                    label = { Text("Participation max/semaine") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Niveau d'énergie")
                NiveauEnergieDropdown(
                    selected = selectedNiveauEnergie,
                    onSelectionChange = { selectedNiveauEnergie = it }
                )

                Text("Disponibilités")
                allJours.forEach { jour ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Checkbox(
                            checked = selectedDisponibilites.contains(jour),
                            onCheckedChange = { checked ->
                                if (checked) selectedDisponibilites.add(jour) else selectedDisponibilites.remove(jour)
                            }
                        )
                        Text(jour.name)
                    }
                }

                Text("Incompatibilités")
                availableParticipants.filter { participant == null || it.participant_id != participant.participant_id }
                    .forEach { p ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Checkbox(
                                checked = selectedIncompatibilites.contains(p.participant_id),
                                onCheckedChange = { checked ->
                                    if (checked) selectedIncompatibilites.add(p.participant_id) else selectedIncompatibilites.remove(p.participant_id)
                                }
                            )
                            Text(p.nom)
                        }
                    }

                Text("Préférences")
                availableActivities.forEach { activite ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Checkbox(
                            checked = selectedPreferences.contains(activite.activite_id),
                            onCheckedChange = { checked ->
                                if (checked) selectedPreferences.add(activite.activite_id) else selectedPreferences.remove(activite.activite_id)
                            }
                        )
                        Text(activite.nom)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Préférences alimentaires")
                    OutlinedButton(onClick = onManageRegimes) { Text("Gérer les régimes") }
                }
                availableRegimes.forEach { regime ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Checkbox(
                            checked = selectedPrefAlim.contains(regime.regime_id),
                            onCheckedChange = { checked ->
                                if (checked) selectedPrefAlim.add(regime.regime_id) else selectedPrefAlim.remove(regime.regime_id)
                            }
                        )
                        Text(regime.nom)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Allergies")
                    OutlinedButton(onClick = onManageAllergies) { Text("Gérer les allergies") }
                }
                availableAllergies.forEach { allergy ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Checkbox(
                            checked = selectedAllergies.contains(allergy.allergie_id),
                            onCheckedChange = { checked ->
                                if (checked) selectedAllergies.add(allergy.allergie_id) else selectedAllergies.remove(allergy.allergie_id)
                            }
                        )
                        Text(allergy.nom)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Modes de transport")
                    OutlinedButton(onClick = onManageModeTransport) { Text("Gérer les transports") }
                }
                availableModesTransport.forEach { mode ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Checkbox(
                            checked = selectedModesTransport.contains(mode.mode_transport_id),
                            onCheckedChange = { checked ->
                                if (checked) selectedModesTransport.add(mode.mode_transport_id) else selectedModesTransport.remove(mode.mode_transport_id)
                            }
                        )
                        Text(mode.nom)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Langues parlées")
                    OutlinedButton(onClick = onManageLangues) { Text("Gérer les langues") }
                }
                availableLangues.forEach { langue ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Checkbox(
                            checked = selectedLangues.contains(langue.langue_id),
                            onCheckedChange = { checked ->
                                if (checked) selectedLangues.add(langue.langue_id) else selectedLangues.remove(langue.langue_id)
                            }
                        )
                        Text(langue.nom)
                    }
                }

                Text("Activités passées")
                availableActivities.forEach { activite ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Checkbox(
                            checked = selectedActivitesPassees.contains(activite.activite_id),
                            onCheckedChange = { checked ->
                                if (checked) selectedActivitesPassees.add(activite.activite_id) else selectedActivitesPassees.remove(activite.activite_id)
                            }
                        )
                        Text(activite.nom)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val budget = budgetText.toIntOrNull() ?: 0
                val distance = distanceText.toIntOrNull() ?: 0
                val tempsLibre = tempsLibreText.toIntOrNull() ?: 0
                val age = ageText.toIntOrNull() ?: 0
                val participationMax = participationMaxText.toIntOrNull() ?: 0

                // On crée le participant avec les trucs de base
                val newParticipant = Participant(
                    participant_id = participant?.participant_id ?: 0,
                    nom = nom,
                    budget = budget,
                    distance = distance,
                    temps_libre = tempsLibre,
                    niveau_energie = selectedNiveauEnergie,
                    age = age,
                    participation_max_semaine = participationMax
                )

                // Et on met les jointures dans une data class
                val formData = ParticipantFormData(
                    participant = newParticipant,
                    disponibilites = selectedDisponibilites.toList(),
                    incompatibilites = selectedIncompatibilites.toList(),
                    preferences = selectedPreferences.toList(),
                    preferencesAlimentaires = selectedPrefAlim.toList(),
                    allergies = selectedAllergies.toList(),
                    modesTransport = selectedModesTransport.toList(),
                    langues = selectedLangues.toList(),
                    activitesPassees = selectedActivitesPassees.toList()
                )
                onSave(formData)
            }) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

/**
 * Composable affichant un menu déroulant pour sélectionner le niveau d'énergie
 * @param selected Le niveau d'énergie sélectionné
 * @param onSelectionChange Callback appelé lors de la sélection d'un nouveau niveau d'énergie
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NiveauEnergieDropdown(
    selected: NiveauEnergie,
    onSelectionChange: (NiveauEnergie) -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val options = listOf(NiveauEnergie.faible, NiveauEnergie.moyen, NiveauEnergie.eleve)

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selected.name,
            onValueChange = {},
            readOnly = true,
            label = { Text("Niveau d'énergie") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.name) },
                    onClick = {
                        onSelectionChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}