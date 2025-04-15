package fr.team92.pprog2024.viewmodel.bdd

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.Activite
import kotlinx.coroutines.launch

class ActiviteViewModel(application: Application) : AndroidViewModel(application) {

    private val activiteDao = AppDatabase.getInstance(application).activiteDao()

    private val _activites = MutableLiveData<List<Activite>>()
    val activites: LiveData<List<Activite>> get() = _activites

    init {
        loadActivites()
    }

    private fun loadActivites() {
        viewModelScope.launch {
            _activites.value = activiteDao.getAllActivites()
        }
    }

    fun addActivite(activite: Activite) {
        viewModelScope.launch {
            activiteDao.insertActivite(activite)
            loadActivites()
        }
    }

    fun updateActivite(activite: Activite) {
        viewModelScope.launch {
            activiteDao.updateActivite(activite)
            loadActivites()
        }
    }

    fun deleteActivite(activite: Activite) {
        viewModelScope.launch {
            activiteDao.deleteActivite(activite)
            loadActivites()
        }
    }
}