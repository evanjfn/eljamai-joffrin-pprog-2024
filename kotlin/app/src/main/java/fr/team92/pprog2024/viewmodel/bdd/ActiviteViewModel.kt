package fr.team92.pprog2024.viewmodel.bdd

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import fr.team92.pprog2024.api.ActivitiesApi
import fr.team92.pprog2024.api.repository.ActivityRepository
import fr.team92.pprog2024.api.request.CreateActivityRequest
import fr.team92.pprog2024.api.RetrofitBuilder
import fr.team92.pprog2024.api.request.UpdateActivityRequest
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.dao.ActiviteDao
import fr.team92.pprog2024.data.dao.PendingOpDao
import fr.team92.pprog2024.data.dao.joins.ActiviteAllergiesDao
import fr.team92.pprog2024.data.dao.joins.ActiviteCreneauxDao
import fr.team92.pprog2024.data.dao.joins.ActiviteLanguesDao
import fr.team92.pprog2024.data.dao.joins.ActiviteModesTransportDao
import fr.team92.pprog2024.data.dao.joins.ActiviteRegimesDao
import fr.team92.pprog2024.data.entities.Activite
import kotlinx.coroutines.launch

class ActiviteViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val activiteDao : ActiviteDao = db.activiteDao()
    private val languesDao : ActiviteLanguesDao = db.activiteLanguesDao()
    private val regimesDao : ActiviteRegimesDao = db.activiteRegimesDao()
    private val allergiesDao : ActiviteAllergiesDao = db.activiteAllergiesDao()
    private val modesTransportDao : ActiviteModesTransportDao = db.activiteModesTransportDao()
    private val creneauxDao : ActiviteCreneauxDao = db.activiteCreneauxDao()
    private val pendingOpDao : PendingOpDao = db.pendingOpDao()
    private val api : ActivitiesApi = RetrofitBuilder.activitiesApi
    private val gson = Gson()

    private val repo = ActivityRepository(
        dao = activiteDao,
        activiteAllergiesDao = allergiesDao,
        activiteCreneauxDao = creneauxDao,
        activiteLanguesDao = languesDao,
        activiteModesTransportDao = modesTransportDao,
        activiteRegimesDao = regimesDao,
        opDao = pendingOpDao,
        api = api,
        gson = gson
    )

    val activites: LiveData<List<Activite>> = activiteDao.getAllActivites()

    init {
        viewModelScope.launch {
            repo.flushPending()
            repo.pullAll()
        }
    }

    fun addActivite(request: CreateActivityRequest) = viewModelScope.launch {
        repo.add(request)
    }

    fun updateActivite(activite: Activite) = viewModelScope.launch {
        repo.update(activite)
    }

    fun deleteActivite(id: Int) = viewModelScope.launch {
        val act = activiteDao.getById(id)
        if (act != null) repo.delete(act)
    }
}