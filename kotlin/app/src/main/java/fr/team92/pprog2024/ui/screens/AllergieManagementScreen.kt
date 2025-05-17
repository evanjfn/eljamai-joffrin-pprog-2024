package fr.team92.pprog2024.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.team92.pprog2024.data.entities.Allergie
import fr.team92.pprog2024.viewmodel.bdd.AllergieViewModel

@Composable
fun AllergieManagementScreen(
    viewModel: AllergieViewModel = viewModel(),
    onDismiss: () -> Unit
) {
    val allergies by viewModel.allergies.observeAsState(emptyList())
    var showEditDialog by rememberSaveable { mutableStateOf(false) }
    var allergieName by rememberSaveable { mutableStateOf("") }
    var editingAllergie by rememberSaveable { mutableStateOf<Allergie?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gérer les allergies") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(allergies) { allergie ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(allergie.nom)
                            Row {
                                IconButton(onClick = {
                                    editingAllergie = allergie
                                    allergieName = allergie.nom
                                    showEditDialog = true
                                }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Modifier")
                                }
                                IconButton(onClick = { viewModel.deleteAllergie(allergie) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Supprimer")
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                FloatingActionButton(onClick = {
                    editingAllergie = null
                    allergieName = ""
                    showEditDialog = true
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Ajouter")
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Fermer") }
        }
    )

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text(if (editingAllergie == null) "Ajouter une allergie" else "Modifier une allergie") },
            text = {
                OutlinedTextField(
                    value = allergieName,
                    onValueChange = { allergieName = it },
                    label = { Text("Nom de l'allergie") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (allergieName.isNotBlank()) {
                        if (editingAllergie == null) {
                            viewModel.addAllergie(allergieName)
                        } else {
                            viewModel.updateAllergie(editingAllergie!!.copy(nom = allergieName))
                        }
                        showEditDialog = false
                    }
                }) { Text("Enregistrer") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showEditDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}