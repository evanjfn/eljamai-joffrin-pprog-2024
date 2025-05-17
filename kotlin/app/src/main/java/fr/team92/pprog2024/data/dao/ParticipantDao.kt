package fr.team92.pprog2024.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import fr.team92.pprog2024.data.entities.Participant

@Dao
interface ParticipantDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticipant(participant: Participant): Long

    @Query("SELECT * FROM Participant WHERE participant_id = :id")
    suspend fun getParticipantById(id: Int): Participant?

    @Query("SELECT * FROM Participant")
    fun getAllParticipants(): LiveData<List<Participant>>

    @Update
    suspend fun updateParticipant(participant: Participant)

    @Delete
    suspend fun deleteParticipant(participant: Participant)
}