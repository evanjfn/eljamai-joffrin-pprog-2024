package fr.team92.pprog2024.data.entities.joins

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import fr.team92.pprog2024.data.entities.Activite
import fr.team92.pprog2024.data.entities.ModeTransport

@Entity(
    tableName = "ActiviteModesTransport",
    primaryKeys = ["activite_id", "mode_transport_id"],
    foreignKeys = [
        ForeignKey(
            entity = Activite::class,
            parentColumns = ["activite_id"],
            childColumns = ["activite_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ModeTransport::class,
            parentColumns = ["mode_transport_id"],
            childColumns = ["mode_transport_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("activite_id"),
        Index("mode_transport_id")
    ]
)
data class ActiviteModesTransport(
    val activite_id: Int,
    val mode_transport_id: Int
)