package fr.team92.pprog2024.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.team92.pprog2024.viewmodel.RecommendationViewModel


@Composable
fun RecommendationScreen(viewModel: RecommendationViewModel = viewModel()) {
    val participants by viewModel.participants.observeAsState(emptyList())
    val recommendation by viewModel.recommendation.observeAsState()
    val activites by viewModel.activites.observeAsState(emptyList())

    var selectedIds by remember { mutableStateOf(setOf<Int>()) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Sélectionnez des participants :", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        LazyColumn {
            items(participants) { p ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Checkbox(
                        checked = selectedIds.contains(p.participant_id),
                        onCheckedChange = { checked ->
                            selectedIds = if (checked)
                                selectedIds + p.participant_id
                            else
                                selectedIds - p.participant_id
                        }
                    )
                    Text(p.nom, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                // retrouver les Participant objets
                val sel = participants.filter { selectedIds.contains(it.participant_id) }
                viewModel.recommend(sel, activites)
            },
            enabled = selectedIds.isNotEmpty()
        ) {
            Text("Obtenir recommandation")
        }
        Spacer(Modifier.height(24.dp))
        recommendation?.let { (act, score) ->
            Text("Activité recommandée :", style = MaterialTheme.typography.titleMedium)
            Text("$act (score = $score)", style = MaterialTheme.typography.bodyLarge)
        }
    }
}