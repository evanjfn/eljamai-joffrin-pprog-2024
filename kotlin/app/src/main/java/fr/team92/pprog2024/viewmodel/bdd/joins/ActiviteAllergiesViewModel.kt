package fr.team92.pprog2024.viewmodel.bdd.joins

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.joins.ActiviteAllergies
import kotlinx.coroutines.launch

class ActiviteAllergiesViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).activiteAllergiesDao()

    suspend fun fetch(aid: Int): List<ActiviteAllergies> = dao.getByActivite(aid)

    private val _allergies = MutableLiveData<List<ActiviteAllergies>>()
    val allergies: LiveData<List<ActiviteAllergies>> get() = _allergies

    fun loadAllergies(activiteId: Int) {
        viewModelScope.launch {
            _allergies.value = dao.getAllergiesForActivite(activiteId)
        }
    }

    fun addAllergy(allergy: ActiviteAllergies) {
        viewModelScope.launch {
            dao.insert(allergy)
            loadAllergies(allergy.activite_id)
        }
    }

    /** Supprime toutes les allergies pour cette activité */
    fun clearAllergies(activiteId: Int) {
        viewModelScope.launch {
            dao.clearAllergies(activiteId)
        }
    }
}