package fr.team92.pprog2024.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Langue")
data class Langue(
    @PrimaryKey(autoGenerate = true)
    val langue_id: Int = 0,
    val nom: String
)