package fr.team92.pprog2024.data.dao.joins

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.team92.pprog2024.data.entities.joins.ActiviteLangues

@Dao
interface ActiviteLanguesDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(langue: ActiviteLangues)

    @Query("SELECT * FROM ActiviteLangues WHERE activite_id = :activiteId")
    suspend fun getLanguesForActivite(activiteId: Int): List<ActiviteLangues>

    @Query("DELETE FROM ActiviteLangues WHERE activite_id = :activiteId")
    suspend fun clearLangues(activiteId: Int)

    @Query("SELECT * FROM ActiviteLangues WHERE activite_id = :aid")
    suspend fun getByActivite(aid: Int): List<ActiviteLangues>
}