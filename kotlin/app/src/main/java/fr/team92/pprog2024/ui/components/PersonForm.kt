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
import fr.team92.pprog2024.data.entities.NiveauEnergie
import fr.team92.pprog2024.data.entities.Person

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonForm(
    onDismiss: () -> Unit,
    onSave: (Person) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var age by rememberSaveable { mutableStateOf("") }
    var budget by rememberSaveable { mutableStateOf("") }
    var distance by rememberSaveable { mutableStateOf("") }
    var tempsLibre by rememberSaveable { mutableStateOf("") }
    val energyLevels = listOf("FAIBLE", "MOYEN", "ELEVE")
    var niveauEnergieStr by rememberSaveable { mutableStateOf(energyLevels[0]) }
    var expandedEnergy by rememberSaveable { mutableStateOf(false) }
    var participationMax by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajouter un Participant") },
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
                ExposedDropdownMenuBox(
                    expanded = expandedEnergy,
                    onExpandedChange = { expandedEnergy = !expandedEnergy }
                ) {
                    OutlinedTextField(
                        value = niveauEnergieStr,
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
                                    niveauEnergieStr = level
                                    expandedEnergy = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = participationMax,
                    onValueChange = { participationMax = it },
                    label = { Text("Participation max par semaine") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val ageInt = age.toIntOrNull() ?: 0
                val budgetInt = budget.toIntOrNull() ?: 0
                val distanceInt = distance.toIntOrNull() ?: 0
                val tempsLibreInt = tempsLibre.toIntOrNull() ?: 0
                val participationMaxInt = participationMax.toIntOrNull() ?: 0
                val niveauEnergie = try {
                    NiveauEnergie.valueOf(niveauEnergieStr.uppercase())
                } catch (e: Exception) { NiveauEnergie.FAIBLE }
                val newPerson = Person(
                    name = name,
                    age = ageInt,
                    budget = budgetInt,
                    distance = distanceInt,
                    tempsLibre = tempsLibreInt,
                    niveauEnergie = niveauEnergie,
                    participationMaxSemaine = participationMaxInt
                )
                onSave(newPerson)
            }) { Text("Enregistrer") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}