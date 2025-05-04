package fr.team92.pprog2024.viewmodel.bdd

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.Regime
import kotlinx.coroutines.launch

class RegimeViewModel(application: Application) : AndroidViewModel(application) {

    private val regimeDao = AppDatabase.getInstance(application).regimeDao()
    val regimes: LiveData<List<Regime>> = regimeDao.getAllRegimes()

    fun addRegime(regime: Regime) {
        viewModelScope.launch {
            regimeDao.insertRegime(regime)
        }
    }

    fun updateRegime(regime: Regime) {
        viewModelScope.launch {
            regimeDao.updateRegime(regime)
        }
    }

    fun deleteRegime(regime: Regime) {
        viewModelScope.launch {
            regimeDao.deleteRegime(regime)
        }
    }
}