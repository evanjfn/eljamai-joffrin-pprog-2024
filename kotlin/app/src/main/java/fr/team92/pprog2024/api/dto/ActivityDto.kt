package fr.team92.pprog2024.api.dto

data class ActivityDto(
    val activite_id: Int,
    val nom: String,
    val prix: Int,
    val priorite: Int,
    val duree: Int,
    val intensite: String,
    val lieu: String,
    val energie_min: String,
    val distance_moyenne: Int,
    val participation_max_pers: Int,
    val age_min: Int,
    val langues: List<Int>,
    val regimes: List<Int>,
    val allergies: List<Int>,
    val modes_transport: List<Int>,
    val creneaux: List<String>,
    val updatedAt: String,
    val deletedAt: String?,
    val isDeleted: Boolean
)