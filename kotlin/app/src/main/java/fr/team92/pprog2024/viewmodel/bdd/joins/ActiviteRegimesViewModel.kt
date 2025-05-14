package fr.team92.pprog2024.viewmodel.bdd.joins

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.joins.ActiviteRegimes
import kotlinx.coroutines.launch

class ActiviteRegimesViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).activiteRegimesDao()

    private val _regimes = MutableLiveData<List<ActiviteRegimes>>()
    val regimes: LiveData<List<ActiviteRegimes>> get() = _regimes

    suspend fun fetch(aid: Int): List<ActiviteRegimes> = dao.getByActivite(aid)

    fun loadRegimes(activiteId: Int) {
        viewModelScope.launch {
            _regimes.value = dao.getRegimesForActivite(activiteId)
        }
    }

    fun addRegime(regime: ActiviteRegimes) {
        viewModelScope.launch {
            dao.insert(regime)
            loadRegimes(regime.activite_id)
        }
    }

    /** Supprime tous les régimes pour cette activité */
    fun clearRegimes(activiteId: Int) {
        viewModelScope.launch {
            dao.clearRegimes(activiteId)
        }
    }

}