package fr.team92.pprog2024.data.dao.joins

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.team92.pprog2024.data.entities.joins.ParticipantIncompatibilites

@Dao
interface ParticipantIncompatibilitesDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(incompatibilite: ParticipantIncompatibilites)

    // Récupère les incompatibilités pour un participant (en tant que p1)
    @Query("SELECT * FROM ParticipantIncompatibilites WHERE p1_id = :participantId")
    suspend fun getIncompatibilitesForParticipant(participantId: Int): List<ParticipantIncompatibilites>

    @Query("DELETE FROM ParticipantIncompatibilites WHERE p1_id = :pid")
    suspend fun clearIncompatibilites(pid: Int)

    @Query("SELECT * FROM ParticipantIncompatibilites WHERE p1_id = :pid")
    suspend fun getByParticipant(pid: Int): List<ParticipantIncompatibilites>
}