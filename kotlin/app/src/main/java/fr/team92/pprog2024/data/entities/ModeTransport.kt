package fr.team92.pprog2024.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ModeTransport")
data class ModeTransport(
    @PrimaryKey(autoGenerate = true)
    val mode_transport_id: Int = 0,
    val nom: String
)