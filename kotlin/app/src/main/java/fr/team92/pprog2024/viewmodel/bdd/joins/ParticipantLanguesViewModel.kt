package fr.team92.pprog2024.viewmodel.bdd.joins

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.joins.ParticipantLangues
import kotlinx.coroutines.launch

class ParticipantLanguesViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).participantLanguesDao()
    private val _langues = MutableLiveData<List<ParticipantLangues>>()
    val langues: LiveData<List<ParticipantLangues>> get() = _langues

    suspend fun fetch(pid: Int): List<ParticipantLangues> = dao.getByParticipant(pid)

    fun loadLangues(participantId: Int) {
        viewModelScope.launch {
            _langues.value = dao.getLanguesForParticipant(participantId)
        }
    }

    fun addLangue(item: ParticipantLangues) {
        viewModelScope.launch {
            dao.insert(item)
            loadLangues(item.participant_id)
        }
    }

    fun clearLangues(pid: Int) {
        viewModelScope.launch {
            dao.deleteAllForParticipant(pid)
            loadLangues(pid)
        }
    }
}