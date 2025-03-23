package fr.team92.pprog2024.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.team92.pprog2024.data.entities.Activity

/**
 * DAO permettant d'interagir avec la table des activités
 */
@Dao
interface ActivityDao {

    /**
     * Renvoie toutes les activités enregistrées dans la base de données
     * @return la liste des activités
     */
    @Query("SELECT * FROM activites")
    fun getAllActivities(): LiveData<List<Activity>>

    /**
     * Ajoute une activité à la base de données
     * @param activity l'activité à ajouter
     * @return l'identifiant de l'activité ajoutée
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: Activity)

    /**
     * Supprime une activité de la base de données
     * @param activity l'activité à supprimer
     * @return le nombre d'activités supprimées (1 si l'activité a été supprimée, 0 sinon)
     */
    @Delete
    suspend fun deleteActivity(activity: Activity)
}