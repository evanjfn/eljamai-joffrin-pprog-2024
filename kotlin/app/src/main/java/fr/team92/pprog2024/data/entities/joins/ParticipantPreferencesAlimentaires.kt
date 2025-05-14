package fr.team92.pprog2024.data.entities.joins

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import fr.team92.pprog2024.data.entities.Participant
import fr.team92.pprog2024.data.entities.Regime

@Entity(
    tableName = "ParticipantPreferencesAlimentaires",
    primaryKeys = ["participant_id", "regime_id"],
    foreignKeys = [
        ForeignKey(
            entity = Participant::class,
            parentColumns = ["participant_id"],
            childColumns = ["participant_id"],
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
        Index("participant_id"),
        Index("regime_id")
    ]
)
data class ParticipantPreferencesAlimentaires(
    val participant_id: Int,
    val regime_id: Int
)