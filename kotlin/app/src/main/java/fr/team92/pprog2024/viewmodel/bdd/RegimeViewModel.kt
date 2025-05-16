package fr.team92.pprog2024.viewmodel.bdd

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.api.repository.RegimeRepository
import fr.team92.pprog2024.api.RegimesApi
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.Regime
import fr.team92.pprog2024.data.dao.RegimeDao
import fr.team92.pprog2024.data.dao.PendingOpDao
import fr.team92.pprog2024.api.RetrofitBuilder
import com.google.gson.Gson
import kotlinx.coroutines.launch

class RegimeViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val regimeDao : RegimeDao = db.regimeDao()
    private val pendingOpDao : PendingOpDao = db.pendingOpDao()
    private val api : RegimesApi = RetrofitBuilder.regimesApi
    private val gson = Gson()

    private val repo = RegimeRepository(
        dao = regimeDao,
        opDao = pendingOpDao,
        api = api,
        gson = gson
    )

    val regimes: LiveData<List<Regime>> = regimeDao.getAllRegimes()

    fun addRegime(nom: String) = viewModelScope.launch {
        repo.add(nom)
    }

    fun updateRegime(regime: Regime) = viewModelScope.launch {
        repo.update(regime)
    }

    fun deleteRegime(regime: Regime) = viewModelScope.launch {
        repo.delete(regime)
    }
}