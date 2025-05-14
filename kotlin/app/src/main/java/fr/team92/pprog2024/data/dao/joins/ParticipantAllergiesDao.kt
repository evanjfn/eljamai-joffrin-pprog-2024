package fr.team92.pprog2024.data.dao.joins

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.team92.pprog2024.data.entities.joins.ParticipantAllergies

@Dao
interface ParticipantAllergiesDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(allergie: ParticipantAllergies)

    @Query("SELECT * FROM ParticipantAllergies WHERE participant_id = :participantId")
    suspend fun getAllergiesForParticipant(participantId: Int): List<ParticipantAllergies>

    @Query("DELETE FROM ParticipantAllergies WHERE participant_id = :pid")
    suspend fun deleteAllergiesForParticipant(pid: Int)

    @Query("SELECT * FROM ParticipantAllergies WHERE participant_id = :pid")
    suspend fun getByParticipant(pid: Int): List<ParticipantAllergies>
}