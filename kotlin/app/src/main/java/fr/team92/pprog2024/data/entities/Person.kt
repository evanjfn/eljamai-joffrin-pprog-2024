package fr.team92.pprog2024.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Représente un participant
 * @property id l'identifiant du participant
 * @property name le nom du participant
 * @property budget le budget du participant
 * @property distance la distance maximale que le participant est prêt à parcourir
 * @property tempsLibre le temps libre du participant
 * @property niveauEnergie le niveau d'énergie du participant
 * @property age l'âge du participant
 * @property participationMaxSemaine le nombre maximum de participations par semaine
 */
@Entity(tableName = "participants")
data class Person(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "participant_id")
    val id: Int = 0,

    @ColumnInfo(name = "nom")
    val name: String,

    val budget: Int,

    val distance: Int,

    @ColumnInfo(name = "temps_libre")
    val tempsLibre: Int,

    @ColumnInfo(name = "niveau_energie")
    val niveauEnergie: NiveauEnergie,

    val age: Int,

    @ColumnInfo(name = "participation_max_semaine")
    val participationMaxSemaine: Int
)

/**
 * Enumération des niveaux d'énergie
 */
enum class NiveauEnergie {
    FAIBLE, MOYEN, ELEVE
}