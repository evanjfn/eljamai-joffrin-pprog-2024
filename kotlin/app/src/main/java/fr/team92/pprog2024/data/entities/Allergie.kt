package fr.team92.pprog2024.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Allergie")
data class Allergie(
    @PrimaryKey(autoGenerate = true)
    val allergie_id: Int = 0,
    val nom: String
)