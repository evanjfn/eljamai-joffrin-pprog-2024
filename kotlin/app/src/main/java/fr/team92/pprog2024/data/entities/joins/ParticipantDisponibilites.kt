package fr.team92.pprog2024.data.entities.joins

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import fr.team92.pprog2024.data.entities.Participant
import fr.team92.pprog2024.data.entities.enums.JourSemaine

@Entity(
    tableName = "ParticipantDisponibilites",
    primaryKeys = ["participant_id", "jour"],
    foreignKeys = [
        ForeignKey(
            entity = Participant::class,
            parentColumns = ["participant_id"],
            childColumns = ["participant_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["participant_id"]),
        Index(value = ["jour"])
    ]
)
data class ParticipantDisponibilites(
    val participant_id: Int,
    val jour: JourSemaine
)