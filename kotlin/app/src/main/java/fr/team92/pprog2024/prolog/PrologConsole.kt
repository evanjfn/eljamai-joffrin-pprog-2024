package fr.team92.pprog2024.prolog

import it.unibo.tuprolog.core.Struct
import it.unibo.tuprolog.core.parsing.TermParser
import it.unibo.tuprolog.solve.MutableSolver
import it.unibo.tuprolog.solve.Solution
import it.unibo.tuprolog.solve.classic.ClassicSolverFactory
import it.unibo.tuprolog.theory.Theory

class PrologConsole {

    /* On crée un solver mutable (pour qu'il soit interactif selon les commandes)
     * pour résoudre les requêtes avec des bases de connaissances vides.
     */
    private val solver: MutableSolver = ClassicSolverFactory.mutableSolverWithDefaultBuiltins(
        staticKb = Theory.empty(),
        dynamicKb = Theory.empty()
    )

    // Parseur pour transformer les chaînes de caractères en termes Prolog
    private val parser = TermParser.withDefaultOperators()

    /**
     * Exécute une requête ou assertion Prolog selon le type de la commande.
     *
     * @param input La commande à exécuter (requête ou assertion en chaîne de caractères)
     * @return Une chaîne de caractères représentant le résultat de la commande (true, false, etc.)
     */
    fun query(input: String): String {
        return try {
            // On normalise l'entrée pour s'assurer qu'elle se termine par un point
            val normalizedInput = normalizeInput(input)

            // On détermine si la commande est une assertion ou une requête
            if (isAssertion(normalizedInput)) {
                handleAssertion(normalizedInput)
            } else {
                executeQuery(normalizedInput)
            }
        } catch (e: Exception) {
            "Erreur : ${e.message ?: "Erreur inconnue"}"
        }
    }

    /**
     * Normalise l'entrée pour supprimer les espaces inutiles et s'assurer qu'elle se termine par un point.
     *
     * @param input L'entrée à normaliser
     * @return L'entrée normalisée (avec un point final)
     */
    private fun normalizeInput(input: String): String {
        val trimmedInput = input.trim()
        return if (trimmedInput.endsWith(".")) trimmedInput else "$trimmedInput."
    }

    /**
     * Traite une assertion Prolog (règle ou fait) et l'ajoute à la base de connaissances.
     *
     * @param input L'assertion à traiter
     * @return "true." si l'assertion a été ajoutée avec succès, sinon un message d'erreur
     */
    private fun handleAssertion(input: String): String {
        val term = parser.parseTerm(input.dropLast(1)) // On retire le point final pour le parsing
        return when {
            term is Struct -> {
                if (input.contains(":-")) {
                    // Règle
                    solver.assertZ(term)
                    "true."
                } else {
                    // Fait
                    solver.assertZ(term)
                    "true."
                }
            }
            else -> "Erreur : Assertion invalide"
        }
    }

    /**
     * Exécute une requête Prolog et retourne le résultat sous forme de chaîne de caractères.
     *
     * @param input La requête à exécuter
     * @return Le résultat de la requête sous forme de chaîne de caractères incluant les substitutions, ou un message d'erreur
     */
    private fun executeQuery(input: String): String {
        val queryTerm = parser.parseStruct(input.dropLast(1)) // On retire le point final pour le parsing
        val solutions = solver.solve(queryTerm).toList() // On résout la requête et on récupère toutes les solutions

        if (solutions.isEmpty()) { // Pas de solution
            return "false."
        }

        // Sinon on construit le résultat en fonction des solutions trouvées
        val resultBuilder = StringBuilder()
        for (solution in solutions) {
            when (solution) {
                is Solution.Yes -> {
                    if (solution.substitution.isEmpty()) { // Substitution vide = fait vrai
                        resultBuilder.append("true.")
                    } else {
                        // On affiche les substitutions (liaisons variable = valeur pour chaque substitution)
                        for ((variable, value) in solution.substitution) {
                            resultBuilder.append("${variable.name} = $value\n")
                        }
                        resultBuilder.append("true.")
                    }
                }
                is Solution.No -> resultBuilder.append("false.")
                is Solution.Halt -> resultBuilder.append("Erreur : ${solution.exception.message}")
            }
        }
        return resultBuilder.toString()
    }

    /**
     * Détermine si une commande est une assertion Prolog (règle ou fait) ou une requête.
     *
     * @param input La commande à analyser
     * @return true si la commande est une assertion, false si c'est une requête
     */
    private fun isAssertion(input: String): Boolean {
        val cleanInput = input.trim()

        // Une règle contenant :- est forcément une assertion
        if (cleanInput.contains(":-")) {
            return true
        }

        // Si ça commence par "assert" (exemple : "assert", "assertz", "asserta", ...), c'est une assertion aussi
        if (cleanInput.startsWith("assert")) {
            return true
        }

        // On vérifie s'il y a des variables (majuscules) ou s'il y a des opérateurs de comparaison typiques des requêtes
        val hasVariables = "[A-Z_]".toRegex().containsMatchIn(cleanInput)
        val looksLikeQuery = cleanInput.contains("=") ||
                cleanInput.contains("is") ||
                cleanInput.contains(">") ||
                cleanInput.contains("<")

        // Si la commande ne contient pas de variables et ne ressemble pas à une requête on considère que c'est une assertion
        return !hasVariables && !looksLikeQuery && !cleanInput.startsWith("?-")
    }
}