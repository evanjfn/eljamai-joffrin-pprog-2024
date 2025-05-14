package fr.team92.pprog2024.viewmodel.bdd.joins

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.joins.ParticipantDisponibilites
import kotlinx.coroutines.launch

class ParticipantDisponibilitesViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).participantDisponibilitesDao()
    private val _disponibilites = MutableLiveData<List<ParticipantDisponibilites>>()
    val disponibilites: LiveData<List<ParticipantDisponibilites>> get() = _disponibilites

    suspend fun fetch(pid: Int): List<ParticipantDisponibilites> = dao.getByParticipant(pid)

    fun loadDisponibilites(participantId: Int) {
        viewModelScope.launch {
            _disponibilites.value = dao.getDisponibilitesForParticipant(participantId)
        }
    }

    fun addDisponibilite(disponibilite: ParticipantDisponibilites) {
        viewModelScope.launch {
            dao.insert(disponibilite)
            loadDisponibilites(disponibilite.participant_id)
        }
    }

    fun clearDisponibilites(participantId: Int) {
        viewModelScope.launch {
            dao.clearDisponibilitesForParticipant(participantId)
            loadDisponibilites(participantId)
        }
    }
}