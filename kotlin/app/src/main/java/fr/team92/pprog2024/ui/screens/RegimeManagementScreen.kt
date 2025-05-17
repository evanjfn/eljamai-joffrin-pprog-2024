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
import fr.team92.pprog2024.data.entities.Regime
import fr.team92.pprog2024.viewmodel.bdd.RegimeViewModel

@Composable
fun RegimeManagementScreen(
    viewModel: RegimeViewModel = viewModel(),
    onDismiss: () -> Unit
) {
    val regimes by viewModel.regimes.observeAsState(emptyList())
    var showEditDialog by rememberSaveable { mutableStateOf(false) }
    var regimeName by rememberSaveable { mutableStateOf("") }
    var editingRegime by rememberSaveable { mutableStateOf<Regime?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gérer les régimes") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(regimes) { regime ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(regime.nom)
                            Row {
                                IconButton(onClick = {
                                    editingRegime = regime
                                    regimeName = regime.nom
                                    showEditDialog = true
                                }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Modifier")
                                }
                                IconButton(onClick = { viewModel.deleteRegime(regime) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Supprimer")
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                FloatingActionButton(onClick = {
                    editingRegime = null
                    regimeName = ""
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
            title = { Text(if (editingRegime == null) "Ajouter un régime" else "Modifier un régime") },
            text = {
                OutlinedTextField(
                    value = regimeName,
                    onValueChange = { regimeName = it },
                    label = { Text("Nom du régime") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (regimeName.isNotBlank()) {
                        if (editingRegime == null) {
                            viewModel.addRegime(regimeName)
                        } else {
                            viewModel.updateRegime(editingRegime!!.copy(nom = regimeName))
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