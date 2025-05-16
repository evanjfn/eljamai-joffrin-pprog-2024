package fr.team92.pprog2024.viewmodel.bdd

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import fr.team92.pprog2024.api.repository.AllergieRepository
import fr.team92.pprog2024.api.AllergiesApi
import fr.team92.pprog2024.api.RetrofitBuilder
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.dao.AllergieDao
import fr.team92.pprog2024.data.dao.PendingOpDao
import fr.team92.pprog2024.data.entities.Allergie
import kotlinx.coroutines.launch

class AllergieViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val allergieDao : AllergieDao = db.allergieDao()
    private val pendingOpDao : PendingOpDao = db.pendingOpDao()
    private val api : AllergiesApi = RetrofitBuilder.allergiesApi
    private val gson = Gson()

    private val repo = AllergieRepository(
        dao = allergieDao,
        opDao = pendingOpDao,
        api = api,
        gson = gson
    )

    val allergies: LiveData<List<Allergie>> = allergieDao.getAllAllergies()

    fun addAllergie(nom: String) = viewModelScope.launch {
        repo.add(nom)
    }

    fun updateAllergie(allergie: Allergie) = viewModelScope.launch {
        repo.update(allergie)
    }

    fun deleteAllergie(allergie: Allergie) = viewModelScope.launch {
        repo.delete(allergie)
    }
}