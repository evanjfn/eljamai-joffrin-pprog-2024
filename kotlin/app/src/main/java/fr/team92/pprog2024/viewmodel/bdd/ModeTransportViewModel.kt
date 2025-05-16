package fr.team92.pprog2024.viewmodel.bdd

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import fr.team92.pprog2024.api.repository.ModeTransportRepository
import fr.team92.pprog2024.api.ModesTransportApi
import fr.team92.pprog2024.api.RetrofitBuilder
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.dao.ModeTransportDao
import fr.team92.pprog2024.data.dao.PendingOpDao
import fr.team92.pprog2024.data.entities.ModeTransport
import kotlinx.coroutines.launch

class ModeTransportViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val modeTransportDao : ModeTransportDao = db.modeTransportDao()
    private val pendingOpDao : PendingOpDao = db.pendingOpDao()
    private val api : ModesTransportApi = RetrofitBuilder.modesTransportApi
    private val gson = Gson()

    private val repo = ModeTransportRepository(
        dao = modeTransportDao,
        opDao = pendingOpDao,
        api = api,
        gson = gson
    )

    val modesTransport: LiveData<List<ModeTransport>> = modeTransportDao.getAllModeTransports()

    fun addModeTransport(nom: String) = viewModelScope.launch {
        repo.add(nom)
    }

    fun updateModeTransport(mode: ModeTransport) = viewModelScope.launch {
        repo.update(mode)
    }

    fun deleteModeTransport(mode: ModeTransport) = viewModelScope.launch {
        repo.delete(mode)
    }
}