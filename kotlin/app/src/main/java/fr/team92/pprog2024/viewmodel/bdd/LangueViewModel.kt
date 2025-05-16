package fr.team92.pprog2024.viewmodel.bdd

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import fr.team92.pprog2024.api.repository.LangueRepository
import fr.team92.pprog2024.api.LanguesApi
import fr.team92.pprog2024.api.RetrofitBuilder
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.dao.LangueDao
import fr.team92.pprog2024.data.dao.PendingOpDao
import fr.team92.pprog2024.data.entities.Langue
import kotlinx.coroutines.launch

class LangueViewModel(application: Application) : AndroidViewModel(application) {

    private val db: AppDatabase = AppDatabase.getInstance(application)
    private val langueDao: LangueDao = db.langueDao()
    private val pendingOpDao: PendingOpDao = db.pendingOpDao()
    private val api: LanguesApi = RetrofitBuilder.languesApi
    private val gson = Gson()

    private val repo = LangueRepository(
        dao = langueDao,
        opDao = pendingOpDao,
        api = api,
        gson = gson
    )

    val langues: LiveData<List<Langue>> = langueDao.getAllLangues()

    fun addLangue(nom: String) {
        viewModelScope.launch {
            repo.add(nom)
        }
    }

    fun updateLangue(langue: Langue) {
        viewModelScope.launch {
            repo.update(langue)
        }
    }

    fun deleteLangue(langue: Langue) {
        viewModelScope.launch {
            repo.delete(langue)
        }
    }
}