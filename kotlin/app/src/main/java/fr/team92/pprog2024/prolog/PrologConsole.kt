package fr.team92.pprog2024.prolog

import it.unibo.tuprolog.core.Struct
import it.unibo.tuprolog.solve.MutableSolver
import it.unibo.tuprolog.solve.Solution
import it.unibo.tuprolog.solve.classic.ClassicSolverFactory

class PrologConsole {

    // Le solveur Prolog
    private val solver: MutableSolver = ClassicSolverFactory.mutableSolverWithDefaultBuiltins()

    /**
     * Exécute une commande Prolog et retourne le résultat.
     */
    fun query(command: String): String {
        return try {
            val query = Struct.of(command.trim())
            val solutions = solver.solve(query).toList()

            when {
                solutions.isEmpty() -> "false."
                else -> solutions.joinToString("\n") { solutionToString(it) }
            }
        } catch (e: Exception) {
            "Erreur lors de l'exécution de la requête : ${e.message}"
        }
    }

    /**
     * Convertit une solution en format lisible Prolog.
     */
    private fun solutionToString(solution: Solution): String {
        return when (solution) {
            is Solution.Yes -> solution.substitution.toString() // retourne les variables liées
            is Solution.No -> "false." // aucune solution trouvée
            is Solution.Halt -> "Erreur: ${solution.exception.message}" // erreur Prolog
        }
    }
}
