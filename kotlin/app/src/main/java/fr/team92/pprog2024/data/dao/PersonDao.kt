package fr.team92.pprog2024.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import fr.team92.pprog2024.data.entities.Person

/**
 * DAO permettant d'interagir avec la table des participants
 */
@Dao
interface PersonDao {

    /**
     * Renvoie tous les participants enregistrés dans la base de données
     * @return la liste des participants
     */
    @Query("SELECT * FROM participants")
    fun getAllPersons(): LiveData<List<Person>>

    /**
     * Ajoute un participant à la base de données
     * @param person le participant à ajouter
     * @return l'identifiant du participant ajouté
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPerson(person: Person)

    /**
     * Supprime un participant de la base de données
     * @param person le participant à supprimer
     * @return le nombre de participants supprimés (1 si le participant a été supprimé, 0 sinon)
     */
    @Delete
    suspend fun deletePerson(person: Person)
}