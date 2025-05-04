package fr.team92.pprog2024.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import fr.team92.pprog2024.data.entities.Langue

@Dao
interface LangueDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLangue(langue: Langue): Long

    @Query("SELECT * FROM Langue")
    fun getAllLangues(): LiveData<List<Langue>>

    @Update
    suspend fun updateLangue(langue: Langue)

    @Delete
    suspend fun deleteLangue(langue: Langue)
}