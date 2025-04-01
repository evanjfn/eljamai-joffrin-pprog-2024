package fr.team92.pprog2024.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.team92.pprog2024.data.entities.Activity

/**
 * Affiche une ligne d'activité
 * @param activity l'activité à afficher
 * @param onDelete la fonction à appeler pour supprimer l'activité
 */
@Composable
fun ActivityRow(activity: Activity, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Nom : ${activity.name}", style = MaterialTheme.typography.titleMedium)
            Text(text = "Prix : ${activity.prix}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Priorité : ${activity.priorite}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Durée : ${activity.duree}h", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Intensité : ${activity.intensite}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Lieu : ${activity.lieu}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Distance Moyenne : ${activity.distanceMoyenne}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Participation Max : ${activity.participationMaxPers}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Âge Min : ${activity.ageMin}", style = MaterialTheme.typography.bodyMedium)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Supprimer")
            }
        }
    }
}