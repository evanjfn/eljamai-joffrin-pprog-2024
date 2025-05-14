package fr.team92.pprog2024.viewmodel.bdd.joins

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.joins.ParticipantIncompatibilites
import kotlinx.coroutines.launch

class ParticipantIncompatibilitesViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).participantIncompatibilitesDao()
    private val _incompatibilites = MutableLiveData<List<ParticipantIncompatibilites>>()
    val incompatibilites: LiveData<List<ParticipantIncompatibilites>> get() = _incompatibilites

    suspend fun fetch(pid: Int): List<ParticipantIncompatibilites> = dao.getByParticipant(pid)

    fun loadIncompatibilites(participantId: Int) {
        viewModelScope.launch {
            _incompatibilites.value = dao.getIncompatibilitesForParticipant(participantId)
        }
    }

    fun addIncompatibilite(incompatibilite: ParticipantIncompatibilites) {
        viewModelScope.launch {
            dao.insert(incompatibilite)
            loadIncompatibilites(incompatibilite.p1_id)
        }
    }

    fun clearIncompatibilites(pid: Int) {
        viewModelScope.launch {
            dao.clearIncompatibilites(pid)
            loadIncompatibilites(pid)
        }

    }
}