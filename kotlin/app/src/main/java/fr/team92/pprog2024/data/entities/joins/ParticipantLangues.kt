package fr.team92.pprog2024.data.entities.joins

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import fr.team92.pprog2024.data.entities.Participant
import fr.team92.pprog2024.data.entities.Langue

@Entity(
    tableName = "ParticipantLangues",
    primaryKeys = ["participant_id", "langue_id"],
    foreignKeys = [
        ForeignKey(
            entity = Participant::class,
            parentColumns = ["participant_id"],
            childColumns = ["participant_id"],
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
        Index("participant_id"),
        Index("langue_id")
    ]
)
data class ParticipantLangues(
    val participant_id: Int,
    val langue_id: Int
)