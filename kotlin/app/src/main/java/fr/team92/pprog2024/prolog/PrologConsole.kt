package fr.team92.pprog2024.prolog

import android.util.Log
import it.unibo.tuprolog.core.Clause
import it.unibo.tuprolog.core.Struct
import it.unibo.tuprolog.core.parsing.TermParser
import it.unibo.tuprolog.core.parsing.parse
import it.unibo.tuprolog.solve.MutableSolver
import it.unibo.tuprolog.solve.Solution
import it.unibo.tuprolog.solve.classic.ClassicSolverFactory
import it.unibo.tuprolog.theory.Theory
import it.unibo.tuprolog.theory.parsing.parse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PrologConsole {

    /* On crée un solver mutable pour résoudre les requêtes avec des bases de connaissances vides.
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
     * Réinitialise la base de connaissances
     */
    fun reset() {
        solver.resetStaticKb()
        solver.resetDynamicKb()
        declaredDynamics.clear()
    }

    /**
     * Exécute une requête ou assertion Prolog selon le type de la commande.
     */
    fun query(input: String): String {
        return try {
            // On normalise l'entrée pour s'assurer qu'elle se termine par un point
            val normalizedInput = normalizeInput(input)
            val trimmedInput = normalizedInput.trim()

            // Si la commande commence par "dynamic" ou "assert", c'est une assertion
            if (trimmedInput.startsWith("dynamic") || trimmedInput.startsWith("assert")) {
                handleAssertion(trimmedInput)
            } else {
                executeQuery(trimmedInput)
            }
        } catch (e: Exception) {
            "Erreur : ${e.message ?: "Erreur inconnue"}"
        }
    }

    /**
     * Normalise l'entrée pour supprimer les espaces inutiles et s'assurer qu'elle se termine par un point.
     */
    private fun normalizeInput(input: String): String {
        val trimmedInput = input.trim()
        return if (trimmedInput.endsWith(".")) trimmedInput else "$trimmedInput."
    }

    /**
     * Traite une assertion Prolog (règle ou fait) et l'ajoute à la base de connaissances.
     */
    private fun handleAssertion(input: String): String {
        val trimmedInput = input.trim()
        if (trimmedInput.startsWith("dynamic")) {
            val commandWithoutDot = if (trimmedInput.endsWith(".")) trimmedInput.dropLast(1) else trimmedInput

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
        return try {
            // On parse le terme sans le point final
            val term = parser.parseTerm(input.dropLast(1))
            // Si le terme est une assertion avec le functor "assertz", on extrait le terme intérieur
            val actualTerm = if (term is Struct && term.functor == "assertz" && term.args.size == 1) {
                term.args[0] as? Struct ?: term
            } else {
                term
            }
            if (actualTerm is Struct) {
                val key = Pair(actualTerm.functor, actualTerm.args.size)
                if (!declaredDynamics.contains(key)) {
                    declaredDynamics.add(key)
                }
                solver.assertZ(actualTerm)
                "true."
            } else {
                "Erreur : Assertion invalide"
            }
        } catch (e: Exception) {
            return "Erreur : Syntaxe invalide"
        }
    }

    /**
     * Exécute une requête Prolog et retourne le résultat sous forme de chaîne de caractères.
     */
    private fun executeQuery(input: String): String {
        val queryTerm = parser.parseStruct(input.dropLast(1))
        val key = Pair(queryTerm.functor, queryTerm.args.size)

        val predicatExiste = solver.staticKb.clauses.any {
            it.head?.functor == queryTerm.functor && it.head?.arity == queryTerm.arity
        } || solver.dynamicKb.clauses.any {
            it.head?.functor == queryTerm.functor && it.head?.arity == queryTerm.arity
        } || declaredDynamics.contains(key)

        if (!predicatExiste) {
            return "ERROR: Unknown procedure: ${queryTerm.functor}/${queryTerm.arity}"
        }

        val solution: Solution = solver.solveOnce(queryTerm)

        return when {
            solution.isYes -> {
                val substitution = solution.substitution
                if (substitution.isEmpty()) {
                    "true."
                } else {
                    substitution.toString() + "."
                }
            }
            solution.isNo -> "false."
            solution.isHalt -> {
                val exception = solution.exception
                "Erreur: ${exception?.javaClass?.simpleName ?: "Inconnue"} - ${exception?.message ?: "Pas de détails"}"
            }
            else -> "error: État de solution non défini."
        }
    }

    /**
     * Charge le contenu d'un fichier Prolog dans la console.
     */
    suspend fun loadFileContent(content: String): String = withContext(Dispatchers.Default) {
        try {
            // Chargement de la théorie d'un coup
            val theory = Theory.parse(content)
            solver.loadStaticKb(theory)
            "true."
        } catch (e: Exception) {
            Log.e("PrologConsole", "Exception générale", e)
            "Erreur: ${e.javaClass.simpleName}: ${e.message ?: "Erreur inconnue"}"
        }
    }

}
