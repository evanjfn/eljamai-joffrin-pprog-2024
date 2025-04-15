package fr.team92.pprog2024.viewmodel.bdd

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.Allergie
import kotlinx.coroutines.launch

class AllergieViewModel(application: Application) : AndroidViewModel(application) {

    private val allergieDao = AppDatabase.getInstance(application).allergieDao()

    private val _allergies = MutableLiveData<List<Allergie>>()
    val allergies: LiveData<List<Allergie>> get() = _allergies

    init {
        loadAllergies()
    }

    private fun loadAllergies() {
        viewModelScope.launch {
            _allergies.value = allergieDao.getAllAllergies()
        }
    }

    fun addAllergie(allergie: Allergie) {
        viewModelScope.launch {
            allergieDao.insertAllergie(allergie)
            loadAllergies()
        }
    }

    fun updateAllergie(allergie: Allergie) {
        viewModelScope.launch {
            allergieDao.updateAllergie(allergie)
            loadAllergies()
        }
    }

    fun deleteAllergie(allergie: Allergie) {
        viewModelScope.launch {
            allergieDao.deleteAllergie(allergie)
            loadAllergies()
        }
    }
}