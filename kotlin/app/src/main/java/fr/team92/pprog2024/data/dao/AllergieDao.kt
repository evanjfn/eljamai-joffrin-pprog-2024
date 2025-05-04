package fr.team92.pprog2024.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import fr.team92.pprog2024.data.entities.Allergie

@Dao
interface AllergieDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllergie(allergie: Allergie): Long

    @Query("SELECT * FROM Allergie")
    fun getAllAllergies(): LiveData<List<Allergie>>

    @Update
    suspend fun updateAllergie(allergie: Allergie)

    @Delete
    suspend fun deleteAllergie(allergie: Allergie)
}