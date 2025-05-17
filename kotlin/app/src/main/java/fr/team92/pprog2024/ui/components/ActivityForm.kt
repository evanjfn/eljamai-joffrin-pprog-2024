package fr.team92.pprog2024.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.team92.pprog2024.data.entities.Activite
import fr.team92.pprog2024.data.entities.enums.*
import fr.team92.pprog2024.viewmodel.bdd.*

/**
 * Data class regroupant les données du formulaire pour une activitée et ses jointures
 * @param activite L'activité à créer ou modifier
 * @param creneaux Liste des jours de la semaine sélectionnés
 * @param allergies Liste des identifiants des allergies sélectionnées
 * @param regimes Liste des identifiants des régimes sélectionnés
 * @param langues Liste des identifiants des langues sélectionnées
 * @param modesTransport Liste des identifiants des modes de transport sélectionnés
 */
data class ActivityFormData(
    val activite: Activite,
    val creneaux: List<JourSemaine>,
    val allergies: List<Int>,
    val regimes: List<Int>,
    val langues: List<Int>,
    val modesTransport: List<Int>
)

/**
 * Composable affichant un dialog permettant d'ajouter ou de modifier une activité ainsi que
 * de gerer ses jointures
 *
 * @param activite L'activité à modifier ou null pour en créer une nouvelle
 * @param onDismiss Fonction appelée lorsque le dialog est fermé
 * @param onSave Fonction appelée lorsque l'utilisateur valide le formulaire
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityFormDialog(
    activite: Activite?,
    initialCreneaux: List<JourSemaine> = emptyList(),
    initialAllergies: List<Int> = emptyList(),
    initialRegimes: List<Int> = emptyList(),
    initialLangues:  List<Int> = emptyList(),
    initialModes:    List<Int> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (ActivityFormData) -> Unit,
    onManageAllergies: () -> Unit,
    onManageRegimes: () -> Unit,
    onManageLangues: () -> Unit,
    onManageModesTransport: () -> Unit
) {
    val allergieVM: AllergieViewModel= viewModel()
    val allAllergies by allergieVM.allergies.observeAsState(emptyList())

    val regimeVM: RegimeViewModel = viewModel()
    val allRegimes by regimeVM.regimes.observeAsState(emptyList())

    val langueVM: LangueViewModel = viewModel()
    val allLangues by langueVM.langues.observeAsState(emptyList())

    val modeVM: ModeTransportViewModel = viewModel()
    val allModes by modeVM.modesTransport.observeAsState(emptyList())

    // Initialisation des champs et des listes de sélection
    var nom by rememberSaveable { mutableStateOf(activite?.nom ?: "") }
    var prixText by rememberSaveable { mutableStateOf(activite?.prix?.toString() ?: "") }
    var prioriteText by rememberSaveable { mutableStateOf(activite?.priorite?.toString() ?: "") }
    var dureeText by rememberSaveable { mutableStateOf(activite?.duree?.toString() ?: "") }

    val intensiteOptions = Intensite.entries
    var selectedIntensite by rememberSaveable { mutableStateOf(activite?.intensite ?: intensiteOptions.first()) }
    var expandedIntensite by rememberSaveable { mutableStateOf(false) }

    val lieuOptions = LieuActivite.entries
    var selectedLieu by rememberSaveable { mutableStateOf(activite?.lieu ?: lieuOptions.first()) }
    var expandedLieu by rememberSaveable { mutableStateOf(false) }

    val energieOptions = NiveauEnergie.entries
    var selectedEnergie by rememberSaveable { mutableStateOf(activite?.energie_min ?: energieOptions.first()) }
    var expandedEnergie by rememberSaveable { mutableStateOf(false) }

    var distanceText by rememberSaveable { mutableStateOf(activite?.distance_moyenne?.toString() ?: "") }
    var participationMaxText by rememberSaveable { mutableStateOf(activite?.participation_max_pers?.toString() ?: "") }
    var ageMinText by rememberSaveable { mutableStateOf(activite?.age_min?.toString() ?: "") }

    // Sélections pour les jointures
    val allJours = JourSemaine.entries
    val selectedCreneaux = rememberSaveable(saver = listSaver(
        save = { it.toList() },
        restore = { it.toMutableStateList() }
    )) { mutableStateListOf<JourSemaine>().apply { addAll(initialCreneaux) } }


    val selectedAllergies = rememberSaveable(saver = listSaver(
        save = { it.toList() },
        restore = { it.toMutableStateList() }
    )) { mutableStateListOf<Int>().apply { addAll(initialAllergies) } }

    val selectedRegimes = rememberSaveable(saver = listSaver(
        save = { it.toList() },
        restore = { it.toMutableStateList() }
    )) { mutableStateListOf<Int>().apply { addAll(initialRegimes) } }

    val selectedLangues = rememberSaveable(saver = listSaver(
        save = { it.toList() },
        restore = { it.toMutableStateList() }
    )) { mutableStateListOf<Int>().apply { addAll(initialLangues) } }

    val selectedModes = rememberSaveable(saver = listSaver(
        save = { it.toList() },
        restore = { it.toMutableStateList() }
    )) { mutableStateListOf<Int>().apply { addAll(initialModes) } }

    // Dialog pour ajouter/modifier une activité
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (activite == null) "Ajouter une activité" else "Modifier activité") },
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
                    value = prixText,
                    onValueChange = { prixText = it },
                    label = { Text("Prix (€)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                OutlinedTextField(
                    value = prioriteText,
                    onValueChange = { prioriteText = it },
                    label = { Text("Priorité") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                OutlinedTextField(
                    value = dureeText,
                    onValueChange = { dureeText = it },
                    label = { Text("Durée (h)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(Modifier.height(12.dp))

                Text("Intensité")
                ExposedDropdownMenuBox(
                    expanded = expandedIntensite,
                    onExpandedChange = { expandedIntensite = !expandedIntensite }
                ) {
                    OutlinedTextField(
                        value = selectedIntensite.name,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedIntensite) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedIntensite,
                        onDismissRequest = { expandedIntensite = false }
                    ) {
                        intensiteOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.name) },
                                onClick = {
                                    selectedIntensite = option
                                    expandedIntensite = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text("Lieu")
                ExposedDropdownMenuBox(
                    expanded = expandedLieu,
                    onExpandedChange = { expandedLieu = !expandedLieu }
                ) {
                    OutlinedTextField(
                        value = selectedLieu.name,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedLieu) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedLieu,
                        onDismissRequest = { expandedLieu = false }
                    ) {
                        lieuOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.name) },
                                onClick = {
                                    selectedLieu = option
                                    expandedLieu = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text("Énergie minimale")
                ExposedDropdownMenuBox(
                    expanded = expandedEnergie,
                    onExpandedChange = { expandedEnergie = !expandedEnergie }
                ) {
                    OutlinedTextField(
                        value = selectedEnergie.name,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedEnergie) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedEnergie,
                        onDismissRequest = { expandedEnergie = false }
                    ) {
                        energieOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.name) },
                                onClick = {
                                    selectedEnergie = option
                                    expandedEnergie = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = distanceText,
                    onValueChange = { distanceText = it },
                    label = { Text("Distance moyenne (km)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                OutlinedTextField(
                    value = participationMaxText,
                    onValueChange = { participationMaxText = it },
                    label = { Text("Participation max/pers") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                OutlinedTextField(
                    value = ageMinText,
                    onValueChange = { ageMinText = it },
                    label = { Text("Âge minimum") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(Modifier.height(12.dp))

                Text("Créneaux disponibles")
                allJours.forEach { jour ->
                    Row {
                        Checkbox(
                            checked = selectedCreneaux.contains(jour),
                            onCheckedChange = { checked ->
                                if (checked) selectedCreneaux.add(jour)
                                else selectedCreneaux.remove(jour)
                            }
                        )
                        Text(jour.name)
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Allergies")
                    OutlinedButton(onClick = onManageAllergies) {
                        Text("Gérer les allergies")
                    }
                }

                allAllergies.forEach { allergie ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = selectedAllergies.contains(allergie.allergie_id),
                            onCheckedChange = { checked ->
                                if (checked) selectedAllergies.add(allergie.allergie_id)
                                else selectedAllergies.remove(allergie.allergie_id)
                            }
                        )
                        Text(allergie.nom)
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Régimes alimentaires")
                    OutlinedButton(onClick = onManageRegimes) {
                        Text("Gérer les régimes")
                    }
                }

                allRegimes.forEach { regime ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = selectedRegimes.contains(regime.regime_id),
                            onCheckedChange = { checked ->
                                if (checked) selectedRegimes.add(regime.regime_id)
                                else selectedRegimes.remove(regime.regime_id)
                            }
                        )
                        Text(regime.nom)
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Langues requises")
                    OutlinedButton(onClick = onManageLangues){
                        Text("Gérer les langues")
                    }
                }

                allLangues.forEach { langue ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = selectedLangues.contains(langue.langue_id),
                            onCheckedChange = { checked ->
                                if (checked) selectedLangues.add(langue.langue_id)
                                else selectedLangues.remove(langue.langue_id)
                            }
                        )
                        Text(langue.nom)
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Modes de transport")
                    OutlinedButton(onClick = onManageModesTransport){
                        Text("Gérer les transports")
                    }
                }

                allModes.forEach { mode ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = selectedModes.contains(mode.mode_transport_id),
                            onCheckedChange = { checked ->
                                if (checked) selectedModes.add(mode.mode_transport_id)
                                else selectedModes.remove(mode.mode_transport_id)
                            }
                        )
                        Text(mode.nom)
                    }
                }



            }
        },
        confirmButton = {
            Button(onClick = {
                val prix = prixText.toIntOrNull() ?: 0
                val priorite = prioriteText.toIntOrNull() ?: 0
                val duree = dureeText.toIntOrNull() ?: 0
                val distance = distanceText.toIntOrNull() ?: 0
                val partMax = participationMaxText.toIntOrNull() ?: 0
                val ageMin = ageMinText.toIntOrNull() ?: 0

                // On crée l'activité avec les données du formulaire
                val newAct = Activite(
                    activite_id = activite?.activite_id ?: 0,
                    nom = nom,
                    prix = prix,
                    priorite = priorite,
                    duree = duree,
                    intensite = selectedIntensite,
                    lieu = selectedLieu,
                    energie_min = selectedEnergie,
                    distance_moyenne = distance,
                    participation_max_pers = partMax,
                    age_min = ageMin
                )

                // On enregistre l'activité et ses jointures
                onSave(
                    ActivityFormData(
                        activite = newAct,
                        creneaux = selectedCreneaux.toList(),
                        allergies = selectedAllergies.toList(),
                        regimes = selectedRegimes.toList(),
                        langues = selectedLangues.toList(),
                        modesTransport = selectedModes.toList()
                    )
                )
            }) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
