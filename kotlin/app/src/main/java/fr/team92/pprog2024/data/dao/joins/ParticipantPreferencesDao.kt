package fr.team92.pprog2024.data.dao.joins

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.team92.pprog2024.data.entities.joins.ParticipantPreferences

@Dao
interface ParticipantPreferencesDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(preference: ParticipantPreferences)

    @Query("SELECT * FROM ParticipantPreferences WHERE participant_id = :participantId")
    suspend fun getPreferencesForParticipant(participantId: Int): List<ParticipantPreferences>

    @Query("DELETE FROM ParticipantPreferences WHERE participant_id = :pid")
    suspend fun clearPreferences(pid: Int)

    @Query("SELECT * FROM ParticipantPreferences WHERE participant_id = :pid")
    suspend fun getByParticipant(pid: Int): List<ParticipantPreferences>
}