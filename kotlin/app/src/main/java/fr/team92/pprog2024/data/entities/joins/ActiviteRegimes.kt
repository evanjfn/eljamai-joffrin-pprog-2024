package fr.team92.pprog2024.data.entities.joins

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import fr.team92.pprog2024.data.entities.Activite
import fr.team92.pprog2024.data.entities.Regime

@Entity(
    tableName = "ActiviteRegimes",
    primaryKeys = ["activite_id", "regime_id"],
    foreignKeys = [
        ForeignKey(
            entity = Activite::class,
            parentColumns = ["activite_id"],
            childColumns = ["activite_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Regime::class,
            parentColumns = ["regime_id"],
            childColumns = ["regime_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("activite_id"),
        Index("regime_id")
    ]
)
data class ActiviteRegimes(
    val activite_id: Int,
    val regime_id: Int
)