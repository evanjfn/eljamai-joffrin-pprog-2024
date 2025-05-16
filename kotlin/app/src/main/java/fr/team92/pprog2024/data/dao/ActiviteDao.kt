package fr.team92.pprog2024.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import fr.team92.pprog2024.data.entities.Activite

@Dao
interface ActiviteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivite(activite: Activite): Long

    @Query("SELECT * FROM Activite")
    fun getAllActivites(): LiveData<List<Activite>>

    @Query("SELECT * FROM Activite WHERE activite_id = :id LIMIT 1")
    suspend fun getById(id: Int): Activite?

    @Update
    suspend fun updateActivite(activite: Activite)

    @Delete
    suspend fun deleteActivite(activite: Activite)
}