package fr.team92.pprog2024.viewmodel.bdd.joins

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.joins.ActiviteModesTransport
import kotlinx.coroutines.launch

class ActiviteModesTransportViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).activiteModesTransportDao()

    private val _modesTransport = MutableLiveData<List<ActiviteModesTransport>>()
    val modesTransport: LiveData<List<ActiviteModesTransport>> get() = _modesTransport

    suspend fun fetch(aid: Int): List<ActiviteModesTransport> = dao.getByActivite(aid)

    fun loadModesTransport(activiteId: Int) {
        viewModelScope.launch {
            _modesTransport.value = dao.getModesTransportForActivite(activiteId)
        }
    }

    fun addModeTransport(item: ActiviteModesTransport) {
        viewModelScope.launch {
            dao.insert(item)
            loadModesTransport(item.activite_id)
        }
    }

    /** Supprime tous les transports pour cette activité */
    fun clearModesTransport(activiteId: Int) {
        viewModelScope.launch {
            dao.clearModesTransport(activiteId)
        }
    }
}