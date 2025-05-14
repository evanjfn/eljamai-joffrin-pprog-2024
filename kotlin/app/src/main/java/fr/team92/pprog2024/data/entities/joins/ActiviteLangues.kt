package fr.team92.pprog2024.data.entities.joins

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import fr.team92.pprog2024.data.entities.Activite
import fr.team92.pprog2024.data.entities.Langue

@Entity(
    tableName = "ActiviteLangues",
    primaryKeys = ["activite_id", "langue_id"],
    foreignKeys = [
        ForeignKey(
            entity = Activite::class,
            parentColumns = ["activite_id"],
            childColumns = ["activite_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Langue::class,
            parentColumns = ["langue_id"],
            childColumns = ["langue_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("activite_id"),
        Index("langue_id")
    ]
)
data class ActiviteLangues(
    val activite_id: Int,
    val langue_id: Int
)