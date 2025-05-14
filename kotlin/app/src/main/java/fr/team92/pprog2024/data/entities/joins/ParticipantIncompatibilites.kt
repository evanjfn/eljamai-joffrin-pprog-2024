package fr.team92.pprog2024.data.entities.joins

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import fr.team92.pprog2024.data.entities.Participant

@Entity(
    tableName = "ParticipantIncompatibilites",
    primaryKeys = ["p1_id", "p2_id"],
    foreignKeys = [
        ForeignKey(
            entity = Participant::class,
            parentColumns = ["participant_id"],
            childColumns = ["p1_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Participant::class,
            parentColumns = ["participant_id"],
            childColumns = ["p2_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["p1_id"]),
        Index(value = ["p2_id"])
    ]
)
data class ParticipantIncompatibilites(
    val p1_id: Int,
    val p2_id: Int
) {
    init {
        require(p1_id != p2_id) { "Les identifiants p1 et p2 doivent être différents." }
    }
}