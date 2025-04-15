package fr.team92.pprog2024.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Regime")
data class Regime(
    @PrimaryKey(autoGenerate = true)
    val regime_id: Int = 0,
    val nom: String
)