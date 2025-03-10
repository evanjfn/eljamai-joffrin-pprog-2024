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

    // Ensemble pour enregistrer les prédicats déclarés en dynamic (nom, arité)
    private val declaredDynamics = mutableSetOf<Pair<String, Int>>()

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
            val trimmedInput = normalizedInput.trim()

            // Si la commande commence par "?-", on la considère comme une requête
            if (trimmedInput.startsWith("?-")) {
                // On retire le préfixe "?-"
                val command = trimmedInput.removePrefix("?-").trim()
                // Si la commande commence par "dynamic" ou "assert", on la traite comme une assertion
                if (command.startsWith("dynamic") || command.startsWith("assert")) {
                    handleAssertion(command)
                } else {
                    executeQuery(command)
                }
            } else if (trimmedInput.startsWith("dynamic") || trimmedInput.startsWith("assert")) {
                // Pour les commandes directes de type "dynamic" ou "assert", on les traite comme des assertions
                handleAssertion(trimmedInput)
            } else {
                // Pour les assertions directes (sans ?-), on vérifie d'abord si le prédicat est déclaré dynamic
                val term = parser.parseTerm(trimmedInput.dropLast(1))
                if (term is Struct) {
                    val key = Pair(term.functor.toString(), term.args.size)
                    if (!declaredDynamics.contains(key)) {
                        return "ERROR: Unknown procedure: ${term.functor}/${term.args.size}"
                    }
                }
                handleAssertion(normalizedInput)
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
        val trimmedInput = input.trim()
        if (trimmedInput.startsWith("dynamic")) {
            val commandWithoutDot = if (trimmedInput.endsWith(".")) {
                trimmedInput.dropLast(1)
            } else trimmedInput

            // On extrait le nom et l'arité du prédicat déclaré en dynamic
            val dynamicRegex = """dynamic\s+([a-zA-Z_]\w*)/(\d+)""".toRegex()
            val match = dynamicRegex.find(commandWithoutDot)
            if (match != null) {
                val (functor, arity) = match.destructured
                declaredDynamics.add(Pair(functor, arity.toInt()))
                return "true."
            }
            return "Erreur : Syntaxe dynamic invalide"
        }
        try {
            val term = parser.parseTerm(input.dropLast(1)) // On retire le point final pour le parsing
            return when {
                term is Struct -> {
                    // On vérifie si le prédicat est déjà déclaré en dynamic
                    val key = Pair(term.functor.toString(), term.args.size)
                    if (!declaredDynamics.contains(key)) {
                        declaredDynamics.add(key)
                    }
                    solver.assertZ(term)
                    "true."
                }
                else -> "Erreur : Assertion invalide"
            }
        } catch (e: Exception) {
            return "Erreur : Syntaxe invalide"
        }
    }

    /**
     * Exécute une requête Prolog et retourne le résultat sous forme de chaîne de caractères.
     *
     * @param input La requête à exécuter
     * @return Le résultat de la requête sous forme de chaîne de caractères incluant les substitutions, ou un message d'erreur
     */
    private fun executeQuery(input: String): String {
        val queryTerm = parser.parseStruct(input.dropLast(1))

        if (queryTerm is Struct) {
            val key = Pair(queryTerm.functor, queryTerm.args.size)
            if (declaredDynamics.contains(key)) {
                // On utilise le solveur pour résoudre la requête
                val solution: Solution = solver.solveOnce(queryTerm)
                return when {
                    solution.isYes -> "true."
                    solution.isNo -> "false."
                    else -> "error."
                }
            } else {
                // Si le prédicat existe dans la base dynamique mais n'est pas déclaré
                val existsInDynamic = solver.dynamicKb.clauses.any { clause ->
                    val head = clause.head
                    head?.let {
                        it.functor == queryTerm.functor &&
                                it.args.size == queryTerm.args.size
                    } ?: false
                }
                if (existsInDynamic) {
                    return "ERROR: Unknown procedure: ${queryTerm.functor}/${queryTerm.args.size}"
                }
            }
        }

        return "ERROR: Unknown procedure: ${queryTerm.functor}/${queryTerm.args.size}"
    }
}