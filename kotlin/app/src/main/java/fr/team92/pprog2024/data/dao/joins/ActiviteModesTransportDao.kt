package fr.team92.pprog2024.data.dao.joins

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.team92.pprog2024.data.entities.joins.ActiviteModesTransport

@Dao
interface ActiviteModesTransportDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(modeTransport: ActiviteModesTransport)

    @Query("SELECT * FROM ActiviteModesTransport WHERE activite_id = :activiteId")
    suspend fun getModesTransportForActivite(activiteId: Int): List<ActiviteModesTransport>

    @Query("DELETE FROM ActiviteModesTransport WHERE activite_id = :activiteId")
    suspend fun clearModesTransport(activiteId: Int)

    @Query("SELECT * FROM ActiviteModesTransport WHERE activite_id = :aid")
    suspend fun getByActivite(aid: Int): List<ActiviteModesTransport>
}