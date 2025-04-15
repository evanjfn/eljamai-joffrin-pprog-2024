package fr.team92.pprog2024.data.entities.joins

import androidx.room.Entity
import androidx.room.ForeignKey
import fr.team92.pprog2024.data.entities.Participant
import fr.team92.pprog2024.data.entities.Activite

@Entity(
    tableName = "ParticipantPreferences",
    primaryKeys = ["participant_id", "activite_id"],
    foreignKeys = [
        ForeignKey(
            entity = Participant::class,
            parentColumns = ["participant_id"],
            childColumns = ["participant_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Activite::class,
            parentColumns = ["activite_id"],
            childColumns = ["activite_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ParticipantPreferences(
    val participant_id: Int,
    val activite_id: Int
)