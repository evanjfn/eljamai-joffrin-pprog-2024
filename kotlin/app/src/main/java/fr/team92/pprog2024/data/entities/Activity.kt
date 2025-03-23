package fr.team92.pprog2024.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Représente une activité
 * @property id l'identifiant de l'activité
 * @property name le nom de l'activité
 * @property prix le prix de l'activité
 * @property priorite la priorité de l'activité
 * @property duree la durée de l'activité
 * @property intensite l'intensité de l'activité
 * @property lieu le lieu de l'activité
 * @property distanceMoyenne la distance moyenne de l'activité
 * @property participationMaxPers le nombre maximum de participants
 * @property ageMin l'âge minimum pour participer à l'activité
 */
@Entity(tableName = "activites")
data class Activity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "activite_id")
    val id: Int = 0,

    @ColumnInfo(name = "nom")
    val name: String,

    val prix: Int,

    val priorite: Int,

    val duree: Int,

    @ColumnInfo(name = "intensite")
    val intensite: IntensiteActivite,

    @ColumnInfo(name = "lieu")
    val lieu: LieuActivite,

    @ColumnInfo(name = "distance_moyenne")
    val distanceMoyenne: Int,

    @ColumnInfo(name = "participation_max_pers")
    val participationMaxPers: Int,

    @ColumnInfo(name = "age_min")
    val ageMin: Int
)

/**
 * Enumération des intensités d'activité
 */
enum class IntensiteActivite {
    CALME, MOYEN, ACTIF, DYNAMIQUE
}

/**
 * Enumération des lieux d'activité
 */
enum class LieuActivite {
    INTERIEUR, EXTERIEUR
}