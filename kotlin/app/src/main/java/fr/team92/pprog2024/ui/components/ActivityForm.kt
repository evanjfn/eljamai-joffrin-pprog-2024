package fr.team92.pprog2024.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fr.team92.pprog2024.data.entities.Activity
import fr.team92.pprog2024.data.entities.IntensiteActivite
import fr.team92.pprog2024.data.entities.LieuActivite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityForm(
    onDismiss: () -> Unit,
    onSave: (Activity) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("") }
    var priorite by rememberSaveable { mutableStateOf("") }
    var duree by rememberSaveable { mutableStateOf("") }

    val intensiteOptions = listOf("CALME", "MOYEN", "ACTIF", "DYNAMIQUE")
    var intensiteStr by rememberSaveable { mutableStateOf(intensiteOptions[0]) }
    var expandedIntensite by rememberSaveable { mutableStateOf(false) }

    val lieuOptions = listOf("INTERIEUR", "EXTERIEUR")
    var lieuStr by rememberSaveable { mutableStateOf(lieuOptions[0]) }
    var expandedLieu by rememberSaveable { mutableStateOf(false) }

    var distanceMoyenne by rememberSaveable { mutableStateOf("") }
    var participationMaxPers by rememberSaveable { mutableStateOf("") }
    var ageMin by rememberSaveable { mutableStateOf("") }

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
                        value = intensiteStr,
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
                                    intensiteStr = option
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
                        value = lieuStr,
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
                                    lieuStr = option
                                    expandedLieu = false
                                }
                            )
                        }
                    }
                }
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
                    value = ageMin,
                    onValueChange = { ageMin = it },
                    label = { Text("Âge Minimum") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val priceInt = price.toIntOrNull() ?: 0
                val prioriteInt = priorite.toIntOrNull() ?: 0
                val dureeInt = duree.toIntOrNull() ?: 0
                val distanceMoyenneInt = distanceMoyenne.toIntOrNull() ?: 0
                val participationMaxPersInt = participationMaxPers.toIntOrNull() ?: 0
                val ageMinInt = ageMin.toIntOrNull() ?: 0
                val intensite = try {
                    IntensiteActivite.valueOf(intensiteStr.uppercase())
                } catch (e: Exception) { IntensiteActivite.CALME }
                val lieu = try {
                    LieuActivite.valueOf(lieuStr.uppercase())
                } catch (e: Exception) { LieuActivite.INTERIEUR }
                val newActivity = Activity(
                    name = name,
                    prix = priceInt,
                    priorite = prioriteInt,
                    duree = dureeInt,
                    intensite = intensite,
                    lieu = lieu,
                    distanceMoyenne = distanceMoyenneInt,
                    participationMaxPers = participationMaxPersInt,
                    ageMin = ageMinInt
                )
                onSave(newActivity)
            }) { Text("Enregistrer") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}