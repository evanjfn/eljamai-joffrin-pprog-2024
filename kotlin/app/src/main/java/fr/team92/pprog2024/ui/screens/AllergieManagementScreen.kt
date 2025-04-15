package fr.team92.pprog2024.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.team92.pprog2024.data.entities.Allergie
import fr.team92.pprog2024.viewmodel.bdd.AllergieViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllergieManagementScreen(
    viewModel: AllergieViewModel = viewModel()
) {
    val allergies by viewModel.allergies.observeAsState(emptyList())
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var allergieName by rememberSaveable { mutableStateOf("") }
    var editingAllergie by rememberSaveable { mutableStateOf<Allergie?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Gérer les allergies") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                allergieName = ""
                editingAllergie = null
                showDialog = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Ajouter")
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(allergies) { allergie ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = allergie.nom)
                    Row {
                        IconButton(onClick = {
                            allergieName = allergie.nom
                            editingAllergie = allergie
                            showDialog = true
                        }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Modifier")
                        }
                        IconButton(onClick = {
                            viewModel.deleteAllergie(allergie)
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Supprimer")
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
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
                            viewModel.addAllergie(Allergie(nom = allergieName))
                        } else {
                            viewModel.updateAllergie(editingAllergie!!.copy(nom = allergieName))
                        }
                        showDialog = false
                    }
                }) { Text("Enregistrer") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDialog = false }) { Text("Annuler") }
            }
        )
    }
}