package fr.team92.pprog2024.viewmodel.bdd.joins

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.joins.ParticipantAllergies
import kotlinx.coroutines.launch

class ParticipantAllergiesViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).participantAllergiesDao()
    private val _allergies = MutableLiveData<List<ParticipantAllergies>>()
    val allergies: LiveData<List<ParticipantAllergies>> get() = _allergies

    suspend fun fetch(pid: Int): List<ParticipantAllergies> = dao.getByParticipant(pid)

    fun loadAllergies(participantId: Int) {
        viewModelScope.launch {
            _allergies.value = dao.getAllergiesForParticipant(participantId)
        }
    }

    fun addAllergy(allergy: ParticipantAllergies) {
        viewModelScope.launch {
            dao.insert(allergy)
            loadAllergies(allergy.participant_id)
        }
    }

    fun clearAllergies(pid: Int) {
        viewModelScope.launch {
            dao.deleteAllergiesForParticipant(pid)
            loadAllergies(pid)
        }
    }
}