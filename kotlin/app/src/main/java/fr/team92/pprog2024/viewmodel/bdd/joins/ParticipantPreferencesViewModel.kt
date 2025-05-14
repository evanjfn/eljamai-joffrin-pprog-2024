package fr.team92.pprog2024.viewmodel.bdd.joins

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.joins.ParticipantPreferences
import kotlinx.coroutines.launch

class ParticipantPreferencesViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).participantPreferencesDao()
    private val _preferences = MutableLiveData<List<ParticipantPreferences>>()
    val preferences: LiveData<List<ParticipantPreferences>> get() = _preferences

    suspend fun fetch(pid: Int): List<ParticipantPreferences> = dao.getByParticipant(pid)


    fun loadPreferences(participantId: Int) {
        viewModelScope.launch {
            _preferences.value = dao.getPreferencesForParticipant(participantId)
        }
    }

    fun addPreference(preference: ParticipantPreferences) {
        viewModelScope.launch {
            dao.insert(preference)
            loadPreferences(preference.participant_id)
        }
    }

    fun clearPreferences(pid: Int) {
        viewModelScope.launch {
            dao.clearPreferences(pid)
            loadPreferences(pid)
        }

    }
}