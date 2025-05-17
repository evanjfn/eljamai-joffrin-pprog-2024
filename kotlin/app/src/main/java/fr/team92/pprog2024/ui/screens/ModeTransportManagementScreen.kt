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
import fr.team92.pprog2024.data.entities.ModeTransport
import fr.team92.pprog2024.viewmodel.bdd.ModeTransportViewModel

@Composable
fun ModeTransportManagementScreen(
    viewModel: ModeTransportViewModel = viewModel(),
    onDismiss: () -> Unit
) {
    val modesTransport by viewModel.modesTransport.observeAsState(emptyList())
    var showEditDialog by rememberSaveable { mutableStateOf(false) }
    var modeName by rememberSaveable { mutableStateOf("") }
    var editingMode by rememberSaveable { mutableStateOf<ModeTransport?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gérer les modes de transport") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(modesTransport) { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(mode.nom)
                            Row {
                                IconButton(onClick = {
                                    editingMode = mode
                                    modeName = mode.nom
                                    showEditDialog = true
                                }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Modifier")
                                }
                                IconButton(onClick = { viewModel.deleteModeTransport(mode) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Supprimer")
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                FloatingActionButton(onClick = {
                    editingMode = null
                    modeName = ""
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
            title = { Text(if (editingMode == null) "Ajouter un mode de transport" else "Modifier un mode de transport") },
            text = {
                OutlinedTextField(
                    value = modeName,
                    onValueChange = { modeName = it },
                    label = { Text("Nom du mode de transport") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (modeName.isNotBlank()) {
                        if (editingMode == null) {
                            viewModel.addModeTransport(modeName)
                        } else {
                            viewModel.updateModeTransport(editingMode!!.copy(nom = modeName))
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