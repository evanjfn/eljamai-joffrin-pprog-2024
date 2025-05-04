package fr.team92.pprog2024.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import fr.team92.pprog2024.data.entities.Regime

@Dao
interface RegimeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegime(regime: Regime): Long

    @Query("SELECT * FROM Regime")
    fun getAllRegimes(): LiveData<List<Regime>>

    @Update
    suspend fun updateRegime(regime: Regime)

    @Delete
    suspend fun deleteRegime(regime: Regime)
}