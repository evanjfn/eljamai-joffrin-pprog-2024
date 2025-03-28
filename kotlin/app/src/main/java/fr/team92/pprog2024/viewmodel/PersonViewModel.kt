package fr.team92.pprog2024.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.Person
import kotlinx.coroutines.launch

/**
 * ViewModel pour les personnes
 * @param application l'application
 * @property personDao le DAO pour les personnes
 * @property persons la liste des personnes
 */
class PersonViewModel(application: Application) : AndroidViewModel(application) {
    private val personDao = AppDatabase.getInstance(application).personDao()
    val persons = personDao.getAllPersons()

    /**
     * Ajoute une personne
     * @param person la personne à ajouter
     */
    fun addPerson(person: Person) {
        viewModelScope.launch {
            personDao.insertPerson(person)
        }
    }

    /**
     * Supprime une personne
     * @param person la personne à supprimer
     */
    fun deletePerson(person: Person) {
        viewModelScope.launch {
            personDao.deletePerson(person)
        }
    }
}