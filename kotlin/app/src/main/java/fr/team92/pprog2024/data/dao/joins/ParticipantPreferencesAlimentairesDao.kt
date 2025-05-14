package fr.team92.pprog2024.data.dao.joins

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.team92.pprog2024.data.entities.joins.ParticipantPreferencesAlimentaires

@Dao
interface ParticipantPreferencesAlimentairesDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(preferenceAlimentaire: ParticipantPreferencesAlimentaires)

    @Query("SELECT * FROM ParticipantPreferencesAlimentaires WHERE participant_id = :participantId")
    suspend fun getPreferencesAlimentairesForParticipant(participantId: Int): List<ParticipantPreferencesAlimentaires>

    @Query("DELETE FROM ParticipantPreferencesAlimentaires WHERE participant_id = :pid")
    suspend fun deleteAllPreferencesAlimentairesForParticipant(pid: Int)

    @Query("SELECT * FROM ParticipantPreferencesAlimentaires WHERE participant_id = :pid")
    suspend fun getByParticipant(pid: Int): List<ParticipantPreferencesAlimentaires>
}