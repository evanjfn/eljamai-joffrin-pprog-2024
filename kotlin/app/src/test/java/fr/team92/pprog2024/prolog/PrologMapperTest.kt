package fr.team92.pprog2024.prolog

import fr.team92.pprog2024.data.entities.Participant
import fr.team92.pprog2024.data.entities.Activite
import fr.team92.pprog2024.data.entities.enums.*
import org.junit.Test
import org.junit.Assert.*

class PrologMapperTest {

    @Test
    fun toPrologTermGenereChaineAttenduePourParticipant() {
        val participant = Participant(
            participant_id = 1,
            nom = "ali",
            budget = 50,
            distance = 10,
            temps_libre = 5,
            niveau_energie = NiveauEnergie.eleve,
            age = 25,
            participation_max_semaine = 3
        )
        val disponibilites = listOf(JourSemaine.lundi, JourSemaine.mardi)
        val incompatibilites = listOf("p2", "p3")
        val preferences = listOf("cinema", "bowling")
        val regimes = listOf("vegetarien")
        val allergies = listOf("arachides")
        val modesTransport = listOf("bus", "voiture")
        val langues = listOf("francais", "anglais")
        val activitesPassees = listOf("cinema")

        val prolog = participant.toPrologTerm(
            disponibilites,
            incompatibilites,
            preferences,
            regimes,
            allergies,
            modesTransport,
            langues,
            activitesPassees
        )
        val chaine = prolog.replace(" ", "")
        println("Chaîne générée (Participant) : $chaine")

        assertTrue(chaine.startsWith("participant("))
        assertTrue(chaine.contains("ali"))
        assertTrue(chaine.contains("[lundi,mardi]"))
        assertTrue(chaine.contains("[p2,p3]"))
        assertTrue(chaine.contains("[cinema,bowling]"))
        assertTrue(chaine.contains("vegetarien"))
        assertTrue(chaine.contains("arachides"))
        assertTrue(chaine.contains("[bus,voiture]"))
        assertTrue(chaine.contains("[francais,anglais]"))
        assertTrue(chaine.contains("[cinema]"))
        assertTrue(chaine.endsWith("3)"))
    }

    @Test
    fun toPrologTermGenereChaineAttenduePourActivite() {
        val activite = Activite(
            activite_id = 1,
            nom = "cinema",
            prix = 10,
            priorite = 2,
            duree = 3,
            intensite = Intensite.calme,
            lieu = LieuActivite.interieur,
            energie_min = NiveauEnergie.faible,
            distance_moyenne = 5,
            participation_max_pers = 2,
            age_min = 12
        )
        val creneaux = listOf(JourSemaine.lundi, JourSemaine.mardi)
        val allergies = listOf("arachides")
        val regimes = listOf("vegetarien")
        val modes = listOf("bus", "voiture")
        val langues = listOf("francais", "anglais")

        val prolog = activite.toPrologTerm(
            creneaux,
            allergies,
            regimes,
            modes,
            langues
        )
        val chaine = prolog.replace(" ", "")
        println("Chaîne générée (Activite) : $chaine")

        assertTrue(chaine.startsWith("activite("))
        assertTrue(chaine.contains("cinema"))
        assertTrue(chaine.contains("[lundi,mardi]"))
        assertTrue(chaine.contains("calme"))
        assertTrue(chaine.contains("interieur"))
        assertTrue(chaine.contains("faible"))
        assertTrue(chaine.contains("[francais,anglais]"))
        assertTrue(chaine.endsWith("12)"))
    }

    @Test
    fun toPrologTermParticipantAvecListesVides() {
        val participant = Participant(
            participant_id = 2,
            nom = "marie",
            budget = 0,
            distance = 0,
            temps_libre = 0,
            niveau_energie = NiveauEnergie.faible,
            age = 99,
            participation_max_semaine = 1
        )
        val disponibilites = emptyList<JourSemaine>()
        val incompatibilites = emptyList<String>()
        val preferences = emptyList<String>()
        val regimes = emptyList<String>()
        val allergies = emptyList<String>()
        val modesTransport = emptyList<String>()
        val langues = emptyList<String>()
        val activitesPassees = emptyList<String>()

        val prolog = participant.toPrologTerm(
            disponibilites,
            incompatibilites,
            preferences,
            regimes,
            allergies,
            modesTransport,
            langues,
            activitesPassees
        )
        val chaine = prolog.replace(" ", "")
        println("Participant listes vides : $chaine")
        // Vérifie qu’il y a bien 8 listes vides dans la chaîne
        assertEquals(8, chaine.windowed(2).count { it == "[]" })
        assertTrue(chaine.contains("marie"))
        assertTrue(chaine.contains("faible"))
        assertTrue(chaine.endsWith("1)"))
    }

    @Test
    fun toPrologTermActiviteAvecListesVides() {
        val activite = Activite(
            activite_id = 2,
            nom = "test",
            prix = 0,
            priorite = 1,
            duree = 1,
            intensite = Intensite.actif,
            lieu = LieuActivite.exterieur,
            energie_min = NiveauEnergie.eleve,
            distance_moyenne = 0,
            participation_max_pers = 1,
            age_min = 0
        )
        val creneaux = emptyList<JourSemaine>()
        val allergies = emptyList<String>()
        val regimes = emptyList<String>()
        val modes = emptyList<String>()
        val langues = emptyList<String>()

        val prolog = activite.toPrologTerm(
            creneaux,
            allergies,
            regimes,
            modes,
            langues
        )
        val chaine = prolog.replace(" ", "")
        println("Activité listes vides : $chaine")
        // Vérifie qu’il y a bien 5 listes vides dans la chaîne
        assertEquals(5, chaine.windowed(2).count { it == "[]" })
        assertTrue(chaine.contains("test"))
        assertTrue(chaine.contains("actif"))
        assertTrue(chaine.contains("exterieur"))
        assertTrue(chaine.contains("eleve"))
        assertTrue(chaine.endsWith("0)"))
    }

    @Test
    fun toPrologTermCaractereSpecialEtAccent() {
        val participant = Participant(
            participant_id = 3,
            nom = "élise-àé",
            budget = 100,
            distance = 10,
            temps_libre = 5,
            niveau_energie = NiveauEnergie.moyen,
            age = 30,
            participation_max_semaine = 5
        )
        val disponibilites = listOf(JourSemaine.mercredi)
        val incompatibilites = listOf("p_@_x")
        val preferences = listOf("randonnée")
        val regimes = listOf("sans_gluten")
        val allergies = listOf("œuf")
        val modesTransport = listOf("métro", "vélo")
        val langues = listOf("français")
        val activitesPassees = listOf("ciné")

        val prolog = participant.toPrologTerm(
            disponibilites,
            incompatibilites,
            preferences,
            regimes,
            allergies,
            modesTransport,
            langues,
            activitesPassees
        )
        val chaine = prolog.replace(" ", "")
        println("Caractères spéciaux : $chaine")
        assertTrue(chaine.contains("élise-àé"))
        assertTrue(chaine.contains("randonnée"))
        assertTrue(chaine.contains("œuf"))
        assertTrue(chaine.contains("sans_gluten"))
        assertTrue(chaine.contains("[métro,vélo]"))
        assertTrue(chaine.contains("français"))
        assertTrue(chaine.contains("[ciné]"))
        assertTrue(chaine.endsWith("5)"))
    }
}
