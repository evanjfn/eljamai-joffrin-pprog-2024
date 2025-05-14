package fr.team92.pprog2024.data.entities.joins

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import fr.team92.pprog2024.data.entities.Activite
import fr.team92.pprog2024.data.entities.enums.JourSemaine

@Entity(
    tableName = "ActiviteCreneaux",
    primaryKeys = ["activite_id", "jour"],
    foreignKeys = [
        ForeignKey(
            entity = Activite::class,
            parentColumns = ["activite_id"],
            childColumns = ["activite_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("activite_id"),
        Index("jour")
    ]
)
data class ActiviteCreneaux(
    val activite_id: Int,
    val jour: JourSemaine
)