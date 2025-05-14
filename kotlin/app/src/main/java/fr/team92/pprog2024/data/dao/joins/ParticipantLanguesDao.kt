package fr.team92.pprog2024.data.dao.joins

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.team92.pprog2024.data.entities.joins.ParticipantLangues

@Dao
interface ParticipantLanguesDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(langue: ParticipantLangues)

    @Query("SELECT * FROM ParticipantLangues WHERE participant_id = :participantId")
    suspend fun getLanguesForParticipant(participantId: Int): List<ParticipantLangues>

    @Query("DELETE FROM ParticipantLangues WHERE participant_id = :pid")
    suspend fun deleteAllForParticipant(pid: Int)

    @Query("SELECT * FROM ParticipantLangues WHERE participant_id = :pid")
    suspend fun getByParticipant(pid: Int): List<ParticipantLangues>
}