package fr.team92.pprog2024.prolog

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.io.PrintWriter
import java.net.Socket

/**
 * Gère la connexion au serveur Prolog via un socket.
 */
class PrologConsole private constructor(
    private val socket: Socket,
    private val writer: PrintWriter,
    private val reader: BufferedReader,
    private val welcome: String,
) {

    companion object {
        private const val HOST = "dev.intra.team92.fr"
        private const val PORT = 60000

        suspend fun create(): PrologConsole = withContext(Dispatchers.IO) {
            val socket = Socket(HOST, PORT)
            val writer = PrintWriter(OutputStreamWriter(socket.getOutputStream(), Charsets.UTF_8), true)
            val reader = BufferedReader(InputStreamReader(socket.getInputStream(), Charsets.UTF_8))
            // Lecture du message de bienvenue et du prompt initial
            val welcome = reader.readLine()  // Message de bienvenue
            val promptLine = reader.readLine()  // Ligne de prompt ("?- ")
            PrologConsole(socket, writer, reader, welcome)
        }
    }

    /**
     * Envoie une requête Prolog au serveur et récupère la réponse.
     * La requête est normalisée pour se terminer par un point.
     */
    suspend fun query(input: String): String = withContext(Dispatchers.IO) {
        try {
            val normalizedInput = if (input.trim().endsWith(".")) input.trim() else "${input.trim()}."
            Log.d("PrologConsole", "Sending query: $normalizedInput")
            writer.println(normalizedInput)

            // Lire toutes les lignes jusqu'au prompt
            val responseLines = mutableListOf<String>()
            while (true) {
                val line = reader.readLine() ?: break
                if (line.trim() == "?-") break
                responseLines.add(line)
            }

            val response = responseLines.joinToString("\n")
            Log.d("PrologConsole", "Received full response:\n$response")
            response
        } catch (e: Exception) {
            "Erreur: ${e.message}"
        }
    }

    /**
     * Envoie une commande de chargement de fichier au serveur.
     */
    suspend fun loadFileContent(command: String): String = withContext(Dispatchers.IO) {
        query(command)
    }

    /**
     * Réinitialise la session côté serveur en envoyant la commande "reset.".
     * Renvoie la réponse du serveur.
     */
    suspend fun reset(): String = withContext(Dispatchers.IO) {
        try {
            writer.println("reset.")
            val response = reader.readLine() ?: "Aucune réponse du serveur."
            // On lit et on ignore le prompt ("?- ")
            reader.readLine()
            Log.d("PrologConsole", "Reset response: $response")
            response
        } catch (e: Exception) {
            "Erreur: ${e.message}"
        }
    }

    /**
     * Récupère le message de bienvenue du serveur.
     */
    suspend fun getWelcomeMessage(): String = withContext(Dispatchers.IO) {
        welcome
    }

}
