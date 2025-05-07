package fr.team92.pprog2024.prolog

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ActivIdeasService {

    private var client: ActivIdeasClient? = null

    private suspend fun getClient(): ActivIdeasClient = client
        ?: ActivIdeasClient.create().also { client = it }

    /**
     * Reset de la session Prolog
     */
    suspend fun resetSession() = withContext(Dispatchers.IO) {
        getClient().resetSession()
    }

    /**
     * Envoie la liste de participants
     * @param participants la liste de participants sous forme de termes Prolog
     */
    suspend fun syncParticipants(participants: List<String>) = withContext(Dispatchers.IO) {
        getClient().addParticipants(participants)
    }

    /**
     * Envoie la liste d’activités
     * @param activities la liste d’activités sous forme de termes Prolog
     */
    suspend fun syncActivities(activities: List<String>) = withContext(Dispatchers.IO) {
        getClient().addActivities(activities)
    }

    /**
     * Demande au serveur la meilleure activité pour la liste de participants donnée.
     * Si la liste est de taille 1, la meilleure activité pour cette personne est renvoyée.
     * @param listPart : ex. ["p1","p2",...]
     * @return Pair(nomActivité, score) ou null s’il n’y a aucune activité valide.
     */
    suspend fun getBestFor(listPart: List<String>): Pair<String, Int>? = withContext(Dispatchers.IO) {
        getClient().bestFor(listPart)
    }

    /** Ferme la connexion. */
    fun close() {
        client?.close()
        client = null
    }
}
