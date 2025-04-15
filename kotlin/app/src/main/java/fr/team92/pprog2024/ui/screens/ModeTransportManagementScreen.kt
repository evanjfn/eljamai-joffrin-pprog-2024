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
import fr.team92.pprog2024.data.entities.ModeTransport
import fr.team92.pprog2024.viewmodel.bdd.ModeTransportViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModeTransportManagementScreen(
    viewModel: ModeTransportViewModel = viewModel()
) {
    val modesTransport by viewModel.modesTransport.observeAsState(emptyList())
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var modeName by rememberSaveable { mutableStateOf("") }
    var editingMode by rememberSaveable { mutableStateOf<ModeTransport?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Gérer les modes de transport") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                modeName = ""
                editingMode = null
                showDialog = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Ajouter")
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(modesTransport) { mode ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = mode.nom)
                    Row {
                        IconButton(onClick = {
                            modeName = mode.nom
                            editingMode = mode
                            showDialog = true
                        }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Modifier")
                        }
                        IconButton(onClick = {
                            viewModel.deleteModeTransport(mode)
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
                            viewModel.addModeTransport(ModeTransport(nom = modeName))
                        } else {
                            viewModel.updateModeTransport(editingMode!!.copy(nom = modeName))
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