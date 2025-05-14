package fr.team92.pprog2024.data.dao.joins

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.team92.pprog2024.data.entities.joins.ActivitesPassees

@Dao
interface ActivitesPasseesDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(activitePassee: ActivitesPassees)

    @Query("SELECT * FROM ActivitesPassees WHERE participant_id = :participantId")
    suspend fun getActivitesPasseesForParticipant(participantId: Int): List<ActivitesPassees>

    @Query("DELETE FROM ActivitesPassees WHERE participant_id = :pid")
    suspend fun deleteAllActivitesPasseesForParticipant(pid: Int)

    @Query("SELECT * FROM ActivitesPassees WHERE participant_id = :pid")
    suspend fun getByParticipant(pid: Int): List<ActivitesPassees>
}