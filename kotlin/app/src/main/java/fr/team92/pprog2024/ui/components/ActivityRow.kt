package fr.team92.pprog2024.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.team92.pprog2024.data.entities.Activite
import fr.team92.pprog2024.data.entities.enums.JourSemaine

/**
 * Affiche une activité dans une Card avec les informations principales et
 * les boutons éditer ou supprimer
 *
 * @param activite    L'activite à afficher
 * @param onEdit      appelé lorsqu’on clique sur éditer
 * @param onDelete    appelé lorsqu’on clique sur supprimer
 */
@Composable
fun ActivityRow(
    activite: Activite,
    langues: List<String>,
    regimes: List<String>,
    allergies: List<String>,
    modesTransport: List<String>,
    creneaux: List<JourSemaine>,
    onEdit: (Activite) -> Unit,
    onDelete: (Activite) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Nom : ${activite.nom}", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text("Prix : ${activite.prix}", style = MaterialTheme.typography.bodyMedium)
            Text("Priorité : ${activite.priorite}", style = MaterialTheme.typography.bodyMedium)
            Text("Durée : ${activite.duree}h", style = MaterialTheme.typography.bodyMedium)
            Text("Intensité : ${activite.intensite.name}", style = MaterialTheme.typography.bodyMedium)
            Text("Lieu : ${activite.lieu.name}", style = MaterialTheme.typography.bodyMedium)
            Text("Énergie min : ${activite.energie_min.name}", style = MaterialTheme.typography.bodyMedium)
            Text("Distance : ${activite.distance_moyenne} km", style = MaterialTheme.typography.bodyMedium)
            Text("Max/pers : ${activite.participation_max_pers}", style = MaterialTheme.typography.bodyMedium)
            Text("Âge min : ${activite.age_min}", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(4.dp))
            Text("Langues requises : ${langues.ifEmpty { listOf("Aucune") }.joinToString(", ")}")
            Text("Régimes acceptés : ${regimes.ifEmpty { listOf("Aucun") }.joinToString(", ")}")
            Text("Allergènes exclus : ${allergies.ifEmpty { listOf("Aucun") }.joinToString(", ")}")
            Text("Modes de transport : ${modesTransport.ifEmpty { listOf("Aucun") }.joinToString(", ")}")
            Text("Créneaux : ${creneaux.ifEmpty { listOf("Aucun") }.joinToString(", ")}")
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = { onEdit(activite) }) {
                Icon(Icons.Default.Edit, contentDescription = "Modifier")
            }
            IconButton(onClick = { onDelete(activite) }) {
                Icon(Icons.Default.Delete, contentDescription = "Supprimer")
            }
        }
    }
}