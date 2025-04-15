package fr.team92.pprog2024.viewmodel.bdd

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.Participant
import kotlinx.coroutines.launch

class ParticipantViewModel(application: Application) : AndroidViewModel(application) {

    private val participantDao = AppDatabase.getInstance(application).participantDao()

    private val _participants = MutableLiveData<List<Participant>>()
    val participants: LiveData<List<Participant>> get() = _participants

    init {
        loadParticipants()
    }

    private fun loadParticipants() {
        viewModelScope.launch {
            _participants.value = participantDao.getAllParticipants()
        }
    }

    fun addParticipant(participant: Participant, onResult: (Long) -> Unit) {
        viewModelScope.launch {
            val newId = participantDao.insertParticipant(participant)
            loadParticipants()
            onResult(newId)
        }
    }

    fun updateParticipant(participant: Participant) {
        viewModelScope.launch {
            participantDao.updateParticipant(participant)
            loadParticipants()
        }
    }

    fun deleteParticipant(participant: Participant) {
        viewModelScope.launch {
            participantDao.deleteParticipant(participant)
            loadParticipants()
        }
    }
}