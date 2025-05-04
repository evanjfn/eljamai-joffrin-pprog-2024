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

    val allergies: LiveData<List<Allergie>> = allergieDao.getAllAllergies()

    fun addAllergie(allergie: Allergie) {
        viewModelScope.launch {
            allergieDao.insertAllergie(allergie)
        }
    }

    fun updateAllergie(allergie: Allergie) {
        viewModelScope.launch {
            allergieDao.updateAllergie(allergie)
        }
    }

    fun deleteAllergie(allergie: Allergie) {
        viewModelScope.launch {
            allergieDao.deleteAllergie(allergie)
        }
    }
}