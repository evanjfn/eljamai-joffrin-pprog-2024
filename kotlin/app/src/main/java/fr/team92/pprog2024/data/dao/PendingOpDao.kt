package fr.team92.pprog2024.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import fr.team92.pprog2024.data.entities.PendingOp

@Dao
interface PendingOpDao {
    @Insert
    suspend fun insert(op: PendingOp)

    @Query("SELECT * FROM PendingOp ORDER BY timestamp")
    suspend fun getAll(): List<PendingOp>

    @Delete
    suspend fun delete(op: PendingOp)
}