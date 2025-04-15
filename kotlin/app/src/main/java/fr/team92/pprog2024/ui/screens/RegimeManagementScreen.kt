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
import fr.team92.pprog2024.data.entities.Regime
import fr.team92.pprog2024.viewmodel.bdd.RegimeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegimeManagementScreen(
    viewModel: RegimeViewModel = viewModel()
) {
    val regimes by viewModel.regimes.observeAsState(emptyList())
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var regimeName by rememberSaveable { mutableStateOf("") }
    var editingRegime by rememberSaveable { mutableStateOf<Regime?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Gérer les régimes") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                regimeName = ""
                editingRegime = null
                showDialog = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Ajouter")
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(regimes) { regime ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = regime.nom)
                    Row {
                        IconButton(onClick = {
                            regimeName = regime.nom
                            editingRegime = regime
                            showDialog = true
                        }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Modifier")
                        }
                        IconButton(onClick = {
                            viewModel.deleteRegime(regime)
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
            title = { Text(if (editingRegime == null) "Ajouter un régime" else "Modifier un régime") },
            text = {
                OutlinedTextField(
                    value = regimeName,
                    onValueChange = { regimeName = it },
                    label = { Text("Nom du Régime") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (regimeName.isNotBlank()) {
                        if (editingRegime == null) {
                            viewModel.addRegime(Regime(nom = regimeName))
                        } else {
                            viewModel.updateRegime(editingRegime!!.copy(nom = regimeName))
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