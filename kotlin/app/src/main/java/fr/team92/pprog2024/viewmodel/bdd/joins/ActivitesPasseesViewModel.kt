package fr.team92.pprog2024.viewmodel.bdd.joins

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.joins.ActivitesPassees
import kotlinx.coroutines.launch

class ActivitesPasseesViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).activitesPasseesDao()
    private val _activitesPassees = MutableLiveData<List<ActivitesPassees>>()
    val activitesPassees: LiveData<List<ActivitesPassees>> get() = _activitesPassees

    suspend fun fetch(pid: Int): List<ActivitesPassees> = dao.getByParticipant(pid)

    fun loadActivitesPassees(participantId: Int) {
        viewModelScope.launch {
            _activitesPassees.value = dao.getActivitesPasseesForParticipant(participantId)
        }
    }

    fun addActivitePassee(item: ActivitesPassees) {
        viewModelScope.launch {
            dao.insert(item)
            loadActivitesPassees(item.participant_id)
        }
    }

    fun clearActivitesPassees(pid: Int) {
        viewModelScope.launch {
            dao.deleteAllActivitesPasseesForParticipant(pid)
            loadActivitesPassees(pid)
        }
    }
}