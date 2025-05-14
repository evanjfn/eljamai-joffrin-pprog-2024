package fr.team92.pprog2024.data.dao.joins

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.team92.pprog2024.data.entities.joins.ActiviteCreneaux

@Dao
interface ActiviteCreneauxDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(creneau: ActiviteCreneaux)

    @Query("SELECT * FROM ActiviteCreneaux WHERE activite_id = :activiteId")
    suspend fun getCreneauxForActivite(activiteId: Int): List<ActiviteCreneaux>

    @Query("DELETE FROM ActiviteCreneaux WHERE activite_id = :activiteId")
    suspend fun clearCreneaux(activiteId: Int)

    @Query("SELECT * FROM ActiviteCreneaux WHERE activite_id = :aid")
    suspend fun getByActivite(aid: Int): List<ActiviteCreneaux>
}