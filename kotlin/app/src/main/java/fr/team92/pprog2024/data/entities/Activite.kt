package fr.team92.pprog2024.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import fr.team92.pprog2024.data.entities.enums.Intensite
import fr.team92.pprog2024.data.entities.enums.LieuActivite
import fr.team92.pprog2024.data.entities.enums.NiveauEnergie

@Entity(tableName = "Activite")
data class Activite(
    @PrimaryKey(autoGenerate = true)
    val activite_id: Int = 0,
    val nom: String,
    val prix: Int,
    val priorite: Int,
    val duree: Int,
    val intensite: Intensite,
    val lieu: LieuActivite,
    val energie_min: NiveauEnergie,
    val distance_moyenne: Int,
    val participation_max_pers: Int,
    val age_min: Int
)