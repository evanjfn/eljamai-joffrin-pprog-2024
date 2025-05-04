package fr.team92.pprog2024.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import fr.team92.pprog2024.data.entities.ModeTransport

@Dao
interface ModeTransportDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModeTransport(modeTransport: ModeTransport): Long

    @Query("SELECT * FROM ModeTransport")
    fun getAllModeTransports(): LiveData<List<ModeTransport>>

    @Update
    suspend fun updateModeTransport(modeTransport: ModeTransport)

    @Delete
    suspend fun deleteModeTransport(modeTransport: ModeTransport)
}