package fr.team92.pprog2024.data.dao.joins

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.team92.pprog2024.data.entities.joins.ParticipantModesTransport

@Dao
interface ParticipantModesTransportDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(modeTransport: ParticipantModesTransport)

    @Query("SELECT * FROM ParticipantModesTransport WHERE participant_id = :participantId")
    suspend fun getModesTransportForParticipant(participantId: Int): List<ParticipantModesTransport>

    @Query("DELETE FROM ParticipantModesTransport WHERE participant_id = :pid")
    suspend fun deleteAllForParticipant(pid: Int)

    @Query("SELECT * FROM ParticipantModesTransport WHERE participant_id = :pid")
    suspend fun getByParticipant(pid: Int): List<ParticipantModesTransport>
}