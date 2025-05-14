package fr.team92.pprog2024.data.dao.joins

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.team92.pprog2024.data.entities.joins.ActiviteRegimes

@Dao
interface ActiviteRegimesDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(regime: ActiviteRegimes)

    @Query("SELECT * FROM ActiviteRegimes WHERE activite_id = :activiteId")
    suspend fun getRegimesForActivite(activiteId: Int): List<ActiviteRegimes>

    @Query("DELETE FROM ActiviteRegimes WHERE activite_id = :activiteId")
    suspend fun clearRegimes(activiteId: Int)

    @Query("SELECT * FROM ActiviteRegimes WHERE activite_id = :aid")
    suspend fun getByActivite(aid: Int): List<ActiviteRegimes>
}