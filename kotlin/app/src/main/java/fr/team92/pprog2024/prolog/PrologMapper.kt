package fr.team92.pprog2024.prolog

import fr.team92.pprog2024.data.entities.Participant
import fr.team92.pprog2024.data.entities.Activite
import fr.team92.pprog2024.data.entities.enums.JourSemaine

// Fonctions auxiliaires pour convertir une liste d'éléments en une chaîne de caractères au format Prolog
private fun <T> List<T>.toPrologList(mapper: (T)->String): String =
    joinToString(prefix="[", postfix="]") { mapper(it) }

private fun List<String>.toPrologAtomList() = toPrologList { it }
private fun List<JourSemaine>.toPrologJourList() = toPrologList { it.name }

// Convertit l'entité Participant en termes Prolog
fun Participant.toPrologTerm(
    disponibilites: List<JourSemaine>,
    incompatibilites: List<String>,
    preferences: List<String>,
    regimes: List<String>,
    allergies: List<String>,
    modesTransport: List<String>,
    langues: List<String>,
    activitesPassees: List<String>
): String = buildString {
    append("participant(")
    append("${nom},")
    append("${budget},")
    append(disponibilites.toPrologJourList()).append(",")
    append(incompatibilites.toPrologAtomList()).append(",")
    append(preferences.toPrologAtomList()).append(",")
    append("${distance},")
    append("${temps_libre},")
    append(regimes.toPrologAtomList()).append(",")
    append(allergies.toPrologAtomList()).append(",")
    append("${niveau_energie.name},")
    append(modesTransport.toPrologAtomList()).append(",")
    append(langues.toPrologAtomList()).append(",")
    append("${age},")
    append(activitesPassees.toPrologAtomList()).append(",")
    append("${participation_max_semaine}")
    append(")")
}

// Convertit l'entité Activite en termes Prolog
fun Activite.toPrologTerm(
    creneaux: List<JourSemaine>,
    activiteAllergies: List<String>,
    activiteRegimes: List<String>,
    activiteModes: List<String>,
    activiteLangues: List<String>
): String = buildString {
    append("activite(")
    append("${nom},")
    append("${prix},")
    append(creneaux.toPrologJourList()).append(",")
    append("${priorite},")
    append("${duree},")
    append("${intensite.name},")
    append("${lieu.name},")
    append(activiteAllergies.toPrologAtomList()).append(",")
    append("${energie_min.name},")
    append(activiteRegimes.toPrologAtomList()).append(",")
    append(activiteModes.toPrologAtomList()).append(",")
    append("${distance_moyenne},")
    append("${participation_max_pers},")
    append(activiteLangues.toPrologAtomList()).append(",")
    append("${age_min}")
    append(")")
}
