package fr.team92.pprog2024.data.dao.joins

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.team92.pprog2024.data.entities.joins.ParticipantDisponibilites

@Dao
interface ParticipantDisponibilitesDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(disponibilite: ParticipantDisponibilites)

    @Query("SELECT * FROM ParticipantDisponibilites WHERE participant_id = :participantId")
    suspend fun getDisponibilitesForParticipant(participantId: Int): List<ParticipantDisponibilites>

    @Query("DELETE FROM ParticipantDisponibilites WHERE participant_id = :participantId")
    suspend fun clearDisponibilitesForParticipant(participantId: Int)

    @Query("SELECT * FROM ParticipantDisponibilites WHERE participant_id = :pid")
    suspend fun getByParticipant(pid: Int): List<ParticipantDisponibilites>
}