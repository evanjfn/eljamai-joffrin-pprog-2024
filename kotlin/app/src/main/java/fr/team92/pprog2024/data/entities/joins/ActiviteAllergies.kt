package fr.team92.pprog2024.data.entities.joins

import androidx.room.Entity
import androidx.room.ForeignKey
import fr.team92.pprog2024.data.entities.Activite
import fr.team92.pprog2024.data.entities.Allergie

@Entity(
    tableName = "ActiviteAllergies",
    primaryKeys = ["activite_id", "allergie_id"],
    foreignKeys = [
        ForeignKey(
            entity = Activite::class,
            parentColumns = ["activite_id"],
            childColumns = ["activite_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Allergie::class,
            parentColumns = ["allergie_id"],
            childColumns = ["allergie_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ActiviteAllergies(
    val activite_id: Int,
    val allergie_id: Int
)