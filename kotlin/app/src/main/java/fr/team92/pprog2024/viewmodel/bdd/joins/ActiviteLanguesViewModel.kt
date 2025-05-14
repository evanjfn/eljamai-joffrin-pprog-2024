package fr.team92.pprog2024.viewmodel.bdd.joins

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.joins.ActiviteLangues
import kotlinx.coroutines.launch

class ActiviteLanguesViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).activiteLanguesDao()

    private val _langues = MutableLiveData<List<ActiviteLangues>>()
    val langues: LiveData<List<ActiviteLangues>> get() = _langues

    suspend fun fetch(aid: Int): List<ActiviteLangues> = dao.getByActivite(aid)

    fun loadLangues(activiteId: Int) {
        viewModelScope.launch {
            _langues.value = dao.getLanguesForActivite(activiteId)
        }
    }

    fun addLangue(item: ActiviteLangues) {
        viewModelScope.launch {
            dao.insert(item)
            loadLangues(item.activite_id)
        }
    }

    /** Supprime tous les langues pour cette activité */
    fun clearLangues(activiteId: Int) {
        viewModelScope.launch {
            dao.clearLangues(activiteId)
        }
    }
}