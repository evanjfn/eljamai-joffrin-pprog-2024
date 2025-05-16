package fr.team92.pprog2024.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "PendingOp")
data class PendingOp(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val opType: OpType,
    val entityId: Int?, // null pour insertion
    val payload: String, // JSON d'une requête
    val timestamp: Long = System.currentTimeMillis()
)

enum class OpType { CREATE, UPDATE, DELETE }