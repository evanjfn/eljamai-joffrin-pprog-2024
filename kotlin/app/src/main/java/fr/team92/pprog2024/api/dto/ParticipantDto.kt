package fr.team92.pprog2024.api.dto

data class ParticipantDto(
    val participant_id: Int,
    val nom: String,
    val budget: Int,
    val distance: Int,
    val temps_libre: Int,
    val niveau_energie: String,
    val age: Int,
    val participation_max_semaine: Int,
    val pref_alimentaires: List<Int>,
    val allergies: List<Int>,
    val modes_transport: List<Int>,
    val langues: List<Int>,
    val disponibilites: List<String>,
    val incompatibles: List<Int>,
    val preferences: List<Int>,
    val activites_passees: List<Int>
)