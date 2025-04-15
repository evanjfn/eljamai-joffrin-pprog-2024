package fr.team92.pprog2024.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import fr.team92.pprog2024.data.entities.enums.NiveauEnergie

@Entity(tableName = "Participant")
data class Participant(
    @PrimaryKey(autoGenerate = true)
    val participant_id: Int = 0,
    val nom: String,
    val budget: Int,
    val distance: Int,
    val temps_libre: Int,
    val niveau_energie: NiveauEnergie,
    val age: Int,
    val participation_max_semaine: Int
)
