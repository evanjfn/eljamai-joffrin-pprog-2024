package fr.team92.pprog2024.viewmodel.bdd

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import fr.team92.pprog2024.api.ParticipantApi
import fr.team92.pprog2024.api.RetrofitBuilder
import fr.team92.pprog2024.api.repository.ParticipantRepository
import fr.team92.pprog2024.api.request.ParticipantRequest
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.dao.ParticipantDao
import fr.team92.pprog2024.data.dao.PendingOpDao
import fr.team92.pprog2024.data.dao.joins.ActivitesPasseesDao
import fr.team92.pprog2024.data.dao.joins.ParticipantAllergiesDao
import fr.team92.pprog2024.data.dao.joins.ParticipantDisponibilitesDao
import fr.team92.pprog2024.data.dao.joins.ParticipantIncompatibilitesDao
import fr.team92.pprog2024.data.dao.joins.ParticipantLanguesDao
import fr.team92.pprog2024.data.dao.joins.ParticipantModesTransportDao
import fr.team92.pprog2024.data.dao.joins.ParticipantPreferencesAlimentairesDao
import fr.team92.pprog2024.data.dao.joins.ParticipantPreferencesDao
import fr.team92.pprog2024.data.entities.Participant
import kotlinx.coroutines.launch

class ParticipantViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val participantDao: ParticipantDao = db.participantDao()
    private val participantAllergiesDao: ParticipantAllergiesDao = db.participantAllergiesDao()
    private val participantDisponibilitesDao: ParticipantDisponibilitesDao = db.participantDisponibilitesDao()
    private val participantIncompatibilitesDao: ParticipantIncompatibilitesDao = db.participantIncompatibilitesDao()
    private val participantLanguesDao: ParticipantLanguesDao = db.participantLanguesDao()
    private val participantModesTransportDao: ParticipantModesTransportDao = db.participantModesTransportDao()
    private val participantPreferencesDao: ParticipantPreferencesDao = db.participantPreferencesDao()
    private val participantPrefAlimDao: ParticipantPreferencesAlimentairesDao = db.participantPreferencesAlimentairesDao()
    private val activitesPasseesDao: ActivitesPasseesDao = db.activitesPasseesDao()
    private val pendingOpDao: PendingOpDao = db.pendingOpDao()
    private val api: ParticipantApi = RetrofitBuilder.participantApi
    private val gson = Gson()

    private val repo = ParticipantRepository(
        dao = participantDao,
        participantAllergiesDao = participantAllergiesDao,
        participantDisponibilitesDao = participantDisponibilitesDao,
        participantIncompatibilitesDao = participantIncompatibilitesDao,
        participantLanguesDao = participantLanguesDao,
        participantModesTransportDao = participantModesTransportDao,
        participantPreferencesDao = participantPreferencesDao,
        participantPrefAlimDao = participantPrefAlimDao,
        activitesPasseesDao = activitesPasseesDao,
        opDao = pendingOpDao,
        api = api,
        gson = gson
    )

    val participants: LiveData<List<Participant>> = participantDao.getAllParticipants()

    init {
        viewModelScope.launch {
            repo.flushPending()
            repo.pullAll()
        }
    }

    fun addParticipant(request: ParticipantRequest) = viewModelScope.launch {
        repo.add(request)
    }

    fun updateParticipant(id: Int, request: ParticipantRequest) = viewModelScope.launch {
        repo.update(id, request)
    }

    fun deleteParticipant(participantId: Int) = viewModelScope.launch {
        participantDao.getParticipantById(participantId)?.let { repo.delete(it) }
    }
}