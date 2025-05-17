package fr.team92.pprog2024.prolog

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.io.PrintWriter
import java.net.Socket

/**
 * Gère la connexion au serveur Prolog et l’envoi/lecture des requêtes.
 */
class ActivIdeasClient private constructor(
    private val socket: Socket,
    private val writer: PrintWriter,
    private val reader: BufferedReader
) {
    companion object {
        private const val HOST = "dev.intra.team92.fr"
        private const val PORT = 60001

        /** Se connecte au serveur et lit la ligne de bienvenue. */
        suspend fun create(): ActivIdeasClient = withContext(Dispatchers.IO) {
            val sock = Socket(HOST, PORT)
            val writer = PrintWriter(OutputStreamWriter(sock.getOutputStream(), Charsets.UTF_8), true)
            val reader = BufferedReader(InputStreamReader(sock.getInputStream(), Charsets.UTF_8))
            reader.readLine() // Pour consommer la ligne de bienvenue
            ActivIdeasClient(sock, writer, reader)
        }
    }

    /** Réinitialise la session Prolog. */
    suspend fun resetSession() = withContext(Dispatchers.IO) {
        writer.println("reset.")
        reader.readLine()
    }

    /** Envoie une liste de participants sous forme de termes Prolog. */
    suspend fun addParticipants(terms: List<String>) = withContext(Dispatchers.IO) {
        writer.println("add_participants([${terms.joinToString(",")}]).")
        reader.readLine()
    }

    /** Envoie une liste d’activités sous forme de termes Prolog. */
    suspend fun addActivities(terms: List<String>) = withContext(Dispatchers.IO) {
        writer.println("add_activities([${terms.joinToString(",")}]).")
        reader.readLine()
    }

    /**
     * Demande la meilleure activité pour une personne donnée
     * si plusieurs participants sont fournis,
     * la meilleure activité pour le groupe sinon
     *
     * @return Pair(activité, score) ou null si aucune
     */
    suspend fun bestFor(listPart: List<String>): Pair<String,Int>? = withContext(Dispatchers.IO) {
        // Préparation de la commande
        val cmd = if (listPart.size == 1) {
            "best_person(${listPart[0]},Act,Score)."
        } else {
            "best_group(${listPart.joinToString(prefix="[",postfix="]")},Act,Score)."
        }
        // Envoi de la commande
        writer.println(cmd)

        // Lecture de la réponse
        val line = reader.readLine() ?: return@withContext null
        // On retourne aucune activité si la réponse est "aucune"
        if (line.startsWith("aucune")) return@withContext "aucune" to -1
        // Sinon on parse la ligne
        val (actPart, scorePart) = line.split("""\s*\(score=""".toRegex(), limit=2)
        val activity = actPart.trim()
        val score    = scorePart.removeSuffix(")").toInt()
        activity to score
    }


    fun close() {
        socket.close()
    }
}
