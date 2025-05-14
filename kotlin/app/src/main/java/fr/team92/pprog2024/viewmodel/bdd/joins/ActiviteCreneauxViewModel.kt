package fr.team92.pprog2024.viewmodel.bdd.joins

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.joins.ActiviteCreneaux
import kotlinx.coroutines.launch

class ActiviteCreneauxViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).activiteCreneauxDao()

    suspend fun fetch(aid: Int): List<ActiviteCreneaux> = dao.getByActivite(aid)

    private val _creneaux = MutableLiveData<List<ActiviteCreneaux>>()
    val creneaux: LiveData<List<ActiviteCreneaux>> get() = _creneaux

    fun loadCreneaux(activiteId: Int) {
        viewModelScope.launch {
            _creneaux.value = dao.getCreneauxForActivite(activiteId)
        }
    }

    fun addCreneau(creneau: ActiviteCreneaux) {
        viewModelScope.launch {
            dao.insert(creneau)
            loadCreneaux(creneau.activite_id)
        }
    }

    /** Supprime tous les créneaux pour cette activité */
    fun clearCreneaux(activiteId: Int) {
        viewModelScope.launch {
            dao.clearCreneaux(activiteId)
        }
    }
}