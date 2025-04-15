package fr.team92.pprog2024.ui.screens

import androidx.compose.runtime.Composable

@Composable
fun ActivitiesScreen() {
    /*val activityViewModel: ActivityViewModel = viewModel()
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
    }*/
}
