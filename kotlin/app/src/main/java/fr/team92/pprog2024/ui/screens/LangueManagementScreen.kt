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
import fr.team92.pprog2024.data.entities.Langue
import fr.team92.pprog2024.viewmodel.bdd.LangueViewModel

@Composable
fun LangueManagementScreen(
    viewModel: LangueViewModel = viewModel(),
    onDismiss : () -> Unit
) {
    val langues by viewModel.langues.observeAsState(emptyList())
    var showEditDialog by rememberSaveable { mutableStateOf(false) }
    var langueName by rememberSaveable { mutableStateOf("") }
    var editingLangue by rememberSaveable { mutableStateOf<Langue?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gérer les langues") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(langues) { langue ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(langue.nom)
                            Row {
                                IconButton(onClick = {
                                    editingLangue = langue
                                    langueName = langue.nom
                                    showEditDialog = true
                                }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Modifier")
                                }
                                IconButton(onClick = { viewModel.deleteLangue(langue) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Supprimer")
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                FloatingActionButton(onClick = {
                    editingLangue = null
                    langueName = ""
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
            title = { Text(if (editingLangue == null) "Ajouter une langue" else "Modifier une langue") },
            text = {
                OutlinedTextField(
                    value = langueName,
                    onValueChange = { langueName = it },
                    label = { Text("Nom de la langue") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (langueName.isNotBlank()) {
                        if (editingLangue == null) {
                            viewModel.addLangue(langueName)
                        } else {
                            viewModel.updateLangue(editingLangue!!.copy(nom = langueName))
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