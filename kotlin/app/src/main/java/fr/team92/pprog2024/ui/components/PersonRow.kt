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
import fr.team92.pprog2024.data.entities.Person

/**
 * Affiche une ligne de participant
 * @param person le participant à afficher
 * @param onDelete la fonction à appeler pour supprimer le participant
 */
@Composable
fun PersonRow(person: Person, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Nom : ${person.name}", style = MaterialTheme.typography.titleMedium)
                Text(text = "Âge : ${person.age}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Budget : ${person.budget}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Distance : ${person.distance}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Temps Libre : ${person.tempsLibre}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Niveau d'énergie : ${person.niveauEnergie}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Participation Max/Semaine : ${person.participationMaxSemaine}", style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Supprimer")
            }
        }
    }
}