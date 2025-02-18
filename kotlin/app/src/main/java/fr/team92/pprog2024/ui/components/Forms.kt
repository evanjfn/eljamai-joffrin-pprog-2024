package fr.team92.pprog2024.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonForm(
    onDismiss: () -> Unit,
    onSave: (MutableMap<String, String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var budget by remember { mutableStateOf("") }

    var showAdvanced by remember { mutableStateOf(false) }
    var incompatibilites by remember { mutableStateOf("") }
    var preferences by remember { mutableStateOf("") }
    var distance by remember { mutableStateOf("") }
    var tempsLibre by remember { mutableStateOf("") }
    var preferencesAlimentaires by remember { mutableStateOf("") }
    var allergies by remember { mutableStateOf("") }
    var modesTransport by remember { mutableStateOf("") }
    var langues by remember { mutableStateOf("") }
    var activitesPassees by remember { mutableStateOf("") }
    var participationMax by remember { mutableStateOf("") }

    var showDisponibilites by remember { mutableStateOf(false) }
    val days = listOf("lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi", "dimanche")
    val selectedDays = remember { mutableStateListOf<String>() }

    val energyLevels = listOf("faible", "moyen", "eleve")
    var niveauEnergie by remember { mutableStateOf(energyLevels[0]) }
    var expandedEnergy by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajouter un Participant") },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(8.dp)
            ) {
                Text("Informations de base", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it },
                    label = { Text("Âge") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = budget,
                    onValueChange = { budget = it },
                    label = { Text("Budget") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedButton(
                    onClick = { showDisponibilites = !showDisponibilites },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Text(if (showDisponibilites) "Masquer Disponibilités" else "Ajouter Disponibilités")
                }
                if (showDisponibilites) {
                    days.forEach { day ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            val isChecked = selectedDays.contains(day)
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    if (checked) selectedDays.add(day) else selectedDays.remove(day)
                                }
                            )
                            Text(text = day, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
                OutlinedButton(
                    onClick = { showAdvanced = !showAdvanced },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Text(if (showAdvanced) "Masquer Options Avancées" else "Afficher Options Avancées")
                }
                if (showAdvanced) {
                    OutlinedTextField(
                        value = incompatibilites,
                        onValueChange = { incompatibilites = it },
                        label = { Text("Incompatibilités (ex: Bob,Alice)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = preferences,
                        onValueChange = { preferences = it },
                        label = { Text("Préférences (ex: cinema,bowling)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = distance,
                        onValueChange = { distance = it },
                        label = { Text("Distance maximale (km)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = tempsLibre,
                        onValueChange = { tempsLibre = it },
                        label = { Text("Temps libre par jour (heures)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = preferencesAlimentaires,
                        onValueChange = { preferencesAlimentaires = it },
                        label = { Text("Préférences Alimentaires (ex: vegetarien,halal,sans_gluten)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = allergies,
                        onValueChange = { allergies = it },
                        label = { Text("Allergies (ex: arachides,lactose)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    ExposedDropdownMenuBox(
                        expanded = expandedEnergy,
                        onExpandedChange = { expandedEnergy = !expandedEnergy }
                    ) {
                        OutlinedTextField(
                            value = niveauEnergie,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Niveau d'énergie") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEnergy) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedEnergy,
                            onDismissRequest = { expandedEnergy = false }
                        ) {
                            energyLevels.forEach { level ->
                                DropdownMenuItem(
                                    text = { Text(level) },
                                    onClick = {
                                        niveauEnergie = level
                                        expandedEnergy = false
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = modesTransport,
                        onValueChange = { modesTransport = it },
                        label = { Text("Modes de Transport (ex: voiture,bus,metro)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = langues,
                        onValueChange = { langues = it },
                        label = { Text("Langues Parlées (ex: francais,anglais)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = activitesPassees,
                        onValueChange = { activitesPassees = it },
                        label = { Text("Activités Passées (ex: cinema,bowling)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = participationMax,
                        onValueChange = { participationMax = it },
                        label = { Text("Participation Max par Semaine") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val dispo = selectedDays.joinToString(separator = ",")
                val newPerson = mutableMapOf(
                    "name" to name,
                    "budget" to budget,
                    "disponibilites" to dispo,
                    "incompatibilites" to incompatibilites,
                    "preferences" to preferences,
                    "distance" to distance,
                    "tempsLibre" to tempsLibre,
                    "preferencesAlimentaires" to preferencesAlimentaires,
                    "allergies" to allergies,
                    "niveauEnergie" to niveauEnergie,
                    "modesTransport" to modesTransport,
                    "langues" to langues,
                    "age" to age,
                    "activitesPassees" to activitesPassees,
                    "participationMax" to participationMax
                )
                onSave(newPerson)
            }) { Text("Enregistrer") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityForm(
    onDismiss: () -> Unit,
    onSave: (MutableMap<String, String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }

    var showAdvanced by remember { mutableStateOf(false) }
    var priorite by remember { mutableStateOf("") }
    var duree by remember { mutableStateOf("") }
    var allergiesPossibles by remember { mutableStateOf("") }
    var regimesAlimentairesProposes by remember { mutableStateOf("") }
    var modesTransport by remember { mutableStateOf("") }
    var distanceMoyenne by remember { mutableStateOf("") }
    var participationMaxPers by remember { mutableStateOf("") }
    var languesRequises by remember { mutableStateOf("") }
    var ageMin by remember { mutableStateOf("") }

    var showCreneaux by remember { mutableStateOf(false) }
    val days = listOf("lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi", "dimanche")
    val selectedCreneaux = remember { mutableStateListOf<String>() }

    val intensiteOptions = listOf("calme", "moyen", "actif", "dynamique")
    var intensite by remember { mutableStateOf(intensiteOptions[0]) }
    var expandedIntensite by remember { mutableStateOf(false) }

    val lieuOptions = listOf("intérieur", "extérieur")
    var lieu by remember { mutableStateOf(lieuOptions[0]) }
    var expandedLieu by remember { mutableStateOf(false) }

    val energieOptions = listOf("faible", "moyen", "élevé")
    var energieMinimale by remember { mutableStateOf(energieOptions[0]) }
    var expandedEnergie by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajouter une Activité") },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Prix") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedButton(
                    onClick = { showCreneaux = !showCreneaux },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (showCreneaux) "Masquer Créneaux" else "Ajouter Créneaux")
                }
                if (showCreneaux) {
                    days.forEach { day ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            val isChecked = selectedCreneaux.contains(day)
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    if (checked) selectedCreneaux.add(day) else selectedCreneaux.remove(day)
                                }
                            )
                            Text(text = day, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
                OutlinedButton(
                    onClick = { showAdvanced = !showAdvanced },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Text(if (showAdvanced) "Masquer Paramètres Avancés" else "Afficher Paramètres Avancés")
                }
                if (showAdvanced) {
                    OutlinedTextField(
                        value = priorite,
                        onValueChange = { priorite = it },
                        label = { Text("Priorité") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = duree,
                        onValueChange = { duree = it },
                        label = { Text("Durée (heures)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    ExposedDropdownMenuBox(
                        expanded = expandedIntensite,
                        onExpandedChange = { expandedIntensite = !expandedIntensite }
                    ) {
                        OutlinedTextField(
                            value = intensite,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Intensité") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedIntensite) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedIntensite,
                            onDismissRequest = { expandedIntensite = false }
                        ) {
                            intensiteOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        intensite = option
                                        expandedIntensite = false
                                    }
                                )
                            }
                        }
                    }
                    ExposedDropdownMenuBox(
                        expanded = expandedLieu,
                        onExpandedChange = { expandedLieu = !expandedLieu }
                    ) {
                        OutlinedTextField(
                            value = lieu,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Lieu") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedLieu) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedLieu,
                            onDismissRequest = { expandedLieu = false }
                        ) {
                            lieuOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        lieu = option
                                        expandedLieu = false
                                    }
                                )
                            }
                        }
                    }
                    ExposedDropdownMenuBox(
                        expanded = expandedEnergie,
                        onExpandedChange = { expandedEnergie = !expandedEnergie }
                    ) {
                        OutlinedTextField(
                            value = energieMinimale,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Énergie Minimale") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEnergie) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedEnergie,
                            onDismissRequest = { expandedEnergie = false }
                        ) {
                            energieOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        energieMinimale = option
                                        expandedEnergie = false
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = allergiesPossibles,
                        onValueChange = { allergiesPossibles = it },
                        label = { Text("Allergies Possibles (ex: gluten,lactose)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = regimesAlimentairesProposes,
                        onValueChange = { regimesAlimentairesProposes = it },
                        label = { Text("Régimes Alimentaires Proposés (ex: vegetarien,halal)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = modesTransport,
                        onValueChange = { modesTransport = it },
                        label = { Text("Modes de Transport (ex: voiture,bus,metro)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = distanceMoyenne,
                        onValueChange = { distanceMoyenne = it },
                        label = { Text("Distance Moyenne (km)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = participationMaxPers,
                        onValueChange = { participationMaxPers = it },
                        label = { Text("Participation Max par Participant") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = languesRequises,
                        onValueChange = { languesRequises = it },
                        label = { Text("Langues Requises (ex: francais,anglais)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ageMin,
                        onValueChange = { ageMin = it },
                        label = { Text("Âge Minimum") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val creneauxStr = selectedCreneaux.joinToString(separator = ",")
                val newActivity = mutableMapOf(
                    "name" to name,
                    "price" to price,
                    "creneaux" to creneauxStr,
                    "priorite" to priorite,
                    "duree" to duree,
                    "intensite" to intensite,
                    "lieu" to lieu,
                    "allergiesPossibles" to allergiesPossibles,
                    "energieMinimale" to energieMinimale,
                    "regimesAlimentairesProposes" to regimesAlimentairesProposes,
                    "modesTransport" to modesTransport,
                    "distanceMoyenne" to distanceMoyenne,
                    "participationMaxPers" to participationMaxPers,
                    "languesRequises" to languesRequises,
                    "ageMin" to ageMin
                )
                onSave(newActivity)
            }) { Text("Enregistrer") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}