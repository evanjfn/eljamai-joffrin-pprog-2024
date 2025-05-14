package fr.team92.pprog2024.data.dao.joins

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.team92.pprog2024.data.entities.joins.ActiviteAllergies

@Dao
interface ActiviteAllergiesDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(allergie: ActiviteAllergies)

    @Query("SELECT * FROM ActiviteAllergies WHERE activite_id = :activiteId")
    suspend fun getAllergiesForActivite(activiteId: Int): List<ActiviteAllergies>

    @Query("DELETE FROM ActiviteAllergies WHERE activite_id = :activiteId")
    suspend fun clearAllergies(activiteId: Int)

    @Query("SELECT * FROM ActiviteAllergies WHERE activite_id = :aid")
    suspend fun getByActivite(aid: Int): List<ActiviteAllergies>
}