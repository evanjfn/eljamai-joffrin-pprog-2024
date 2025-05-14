package fr.team92.pprog2024.viewmodel.bdd.joins

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.joins.ParticipantPreferencesAlimentaires
import kotlinx.coroutines.launch

class ParticipantPreferencesAlimentairesViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).participantPreferencesAlimentairesDao()
    private val _preferencesAlimentaires = MutableLiveData<List<ParticipantPreferencesAlimentaires>>()
    val preferencesAlimentaires: LiveData<List<ParticipantPreferencesAlimentaires>> get() = _preferencesAlimentaires

    suspend fun fetch(pid: Int): List<ParticipantPreferencesAlimentaires> = dao.getByParticipant(pid)

    fun loadPreferencesAlimentaires(participantId: Int) {
        viewModelScope.launch {
            _preferencesAlimentaires.value = dao.getPreferencesAlimentairesForParticipant(participantId)
        }
    }

    fun addPreferenceAlimentaire(item: ParticipantPreferencesAlimentaires) {
        viewModelScope.launch {
            dao.insert(item)
            loadPreferencesAlimentaires(item.participant_id)
        }
    }

    fun clearPreferencesAlimentaires(pid: Int) {
        viewModelScope.launch {
            dao.deleteAllPreferencesAlimentairesForParticipant(pid)
            loadPreferencesAlimentaires(pid)
        }
    }
}