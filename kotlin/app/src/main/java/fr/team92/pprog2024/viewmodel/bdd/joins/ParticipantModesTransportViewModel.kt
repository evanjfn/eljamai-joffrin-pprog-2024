package fr.team92.pprog2024.viewmodel.bdd.joins

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.joins.ParticipantModesTransport
import kotlinx.coroutines.launch

class ParticipantModesTransportViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).participantModesTransportDao()
    private val _modesTransport = MutableLiveData<List<ParticipantModesTransport>>()
    val modesTransport: LiveData<List<ParticipantModesTransport>> get() = _modesTransport

    suspend fun fetch(pid: Int): List<ParticipantModesTransport> = dao.getByParticipant(pid)

    fun loadModesTransport(participantId: Int) {
        viewModelScope.launch {
            _modesTransport.value = dao.getModesTransportForParticipant(participantId)
        }
    }

    fun addModeTransport(item: ParticipantModesTransport) {
        viewModelScope.launch {
            dao.insert(item)
            loadModesTransport(item.participant_id)
        }
    }

    fun clearModesTransport(pid: Int) {
        viewModelScope.launch {
            dao.deleteAllForParticipant(pid)
            loadModesTransport(pid)
        }
    }
}