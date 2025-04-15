package fr.team92.pprog2024.viewmodel.bdd

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.Langue
import kotlinx.coroutines.launch

class LangueViewModel(application: Application) : AndroidViewModel(application) {

    private val langueDao = AppDatabase.getInstance(application).langueDao()

    private val _langues = MutableLiveData<List<Langue>>()
    val langues: LiveData<List<Langue>> get() = _langues

    init {
        loadLangues()
    }

    private fun loadLangues() {
        viewModelScope.launch {
            _langues.value = langueDao.getAllLangues()
        }
    }

    fun addLangue(langue: Langue) {
        viewModelScope.launch {
            langueDao.insertLangue(langue)
            loadLangues()
        }
    }

    fun updateLangue(langue: Langue) {
        viewModelScope.launch {
            langueDao.updateLangue(langue)
            loadLangues()
        }
    }

    fun deleteLangue(langue: Langue) {
        viewModelScope.launch {
            langueDao.deleteLangue(langue)
            loadLangues()
        }
    }
}