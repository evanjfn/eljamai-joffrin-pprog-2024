package fr.team92.pprog2024.data.entities.joins

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import fr.team92.pprog2024.data.entities.Participant
import fr.team92.pprog2024.data.entities.ModeTransport

@Entity(
    tableName = "ParticipantModesTransport",
    primaryKeys = ["participant_id", "mode_transport_id"],
    foreignKeys = [
        ForeignKey(
            entity = Participant::class,
            parentColumns = ["participant_id"],
            childColumns = ["participant_id"],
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
        Index("participant_id"),
        Index("mode_transport_id")
    ]
)
data class ParticipantModesTransport(
    val participant_id: Int,
    val mode_transport_id: Int
)