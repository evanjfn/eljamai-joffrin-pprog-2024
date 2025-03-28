package fr.team92.pprog2024.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import fr.team92.pprog2024.data.entities.Activity
import fr.team92.pprog2024.data.AppDatabase
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope

/**
 * ViewModel pour les activités
 * @param application l'application
 * @property activityDao le DAO pour les activités
 * @property activities la liste des activités
 */
class ActivityViewModel(application: Application) : AndroidViewModel(application) {
    private val activityDao = AppDatabase.getInstance(application).activityDao()
    val activities = activityDao.getAllActivities()

    /**
     * Ajoute une activité
     * @param activity l'activité à ajouter
     */
    fun addActivity(activity: Activity) {
        viewModelScope.launch {
            activityDao.insertActivity(activity)
        }
    }

    /**
     * Supprime une activité
     * @param activity l'activité à supprimer
     */
    fun deleteActivity(activity: Activity) {
        viewModelScope.launch {
            activityDao.deleteActivity(activity)
        }
    }
}