package fr.team92.pprog2024.viewmodel.bdd

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.ModeTransport
import kotlinx.coroutines.launch

class ModeTransportViewModel(application: Application) : AndroidViewModel(application) {

    private val modeTransportDao = AppDatabase.getInstance(application).modeTransportDao()

    private val _modesTransport = MutableLiveData<List<ModeTransport>>()
    val modesTransport: LiveData<List<ModeTransport>> get() = _modesTransport

    init {
        loadModesTransport()
    }

    private fun loadModesTransport() {
        viewModelScope.launch {
            _modesTransport.value = modeTransportDao.getAllModeTransports()
        }
    }

    fun addModeTransport(mode: ModeTransport) {
        viewModelScope.launch {
            modeTransportDao.insertModeTransport(mode)
            loadModesTransport()
        }
    }

    fun updateModeTransport(mode: ModeTransport) {
        viewModelScope.launch {
            modeTransportDao.updateModeTransport(mode)
            loadModesTransport()
        }
    }

    fun deleteModeTransport(mode: ModeTransport) {
        viewModelScope.launch {
            modeTransportDao.deleteModeTransport(mode)
            loadModesTransport()
        }
    }
}