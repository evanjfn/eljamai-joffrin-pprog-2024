package fr.team92.pprog2024.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.team92.pprog2024.ui.components.ActivityForm
import fr.team92.pprog2024.ui.components.ActivityRow
import fr.team92.pprog2024.viewmodel.ActivityViewModel

@Composable
fun ActivitiesScreen() {
    val activityViewModel: ActivityViewModel = viewModel()
    val activities by activityViewModel.activities.observeAsState(initial = emptyList())
    var showDialog by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Activités", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(activities) { activity ->
                ActivityRow(activity) { activityViewModel.deleteActivity(activity) }
            }
        }
        Button(onClick = { showDialog = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Ajouter une activité")
        }
    }
    if (showDialog) {
        ActivityForm(
            onDismiss = { showDialog = false },
            onSave = { newActivity ->
                activityViewModel.addActivity(newActivity)
                showDialog = false
            }
        )
    }
}
