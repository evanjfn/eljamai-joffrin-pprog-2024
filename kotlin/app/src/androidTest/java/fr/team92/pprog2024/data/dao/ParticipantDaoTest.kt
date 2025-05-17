package fr.team92.pprog2024.data.dao

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.Participant
import fr.team92.pprog2024.data.entities.enums.*
import kotlinx.coroutines.runBlocking
import org.junit.*

/**
 * Test unitaire pour ParticipantDao avec une base de données Room en mémoire.
 */
class ParticipantDaoTest {

    // Permet d’exécuter les LiveData instantanément
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var db: AppDatabase
    private lateinit var dao: ParticipantDao

    /**
     * Initialise une base en mémoire avant chaque test.
     */
    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.participantDao()
    }

    /**
     * Ferme la base après chaque test.
     */
    @After
    fun closeDb() {
        db.close()
    }

    /**
     * Teste l’insertion puis la récupération d’une activité par son ID.
     */
    @Test
    fun insertAndGetById() = runBlocking {
        val p = Participant(
            participant_id = 1,
            nom = "Ali",
            budget = 100,
            distance = 8,
            temps_libre = 4,
            niveau_energie = NiveauEnergie.eleve,
            age = 22,
            participation_max_semaine = 2
        )
        dao.insertParticipant(p)
        val get = dao.getParticipantById(1)
        Assert.assertNotNull(get)
        Assert.assertEquals(p.nom, get?.nom)
        Assert.assertEquals(p.age, get?.age)
    }

    /**
     * Teste la mise à jour d’un participant existant.
     */
    @Test
    fun updateParticipant() = runBlocking {
        val p = Participant(
            participant_id = 2,
            nom = "Marie",
            budget = 60,
            distance = 5,
            temps_libre = 2,
            niveau_energie = NiveauEnergie.moyen,
            age = 25,
            participation_max_semaine = 3
        )
        dao.insertParticipant(p)
        val updated = p.copy(budget = 200, nom = "Marie Dupont")
        dao.updateParticipant(updated)
        val get = dao.getParticipantById(2)
        Assert.assertEquals(200, get?.budget)
        Assert.assertEquals("Marie Dupont", get?.nom)
    }

    /**
     * Teste la suppression d’un participant.
     */
    @Test
    fun deleteParticipant() = runBlocking {
        val p = Participant(
            participant_id = 3,
            nom = "Test",
            budget = 30,
            distance = 1,
            temps_libre = 1,
            niveau_energie = NiveauEnergie.faible,
            age = 18,
            participation_max_semaine = 1
        )
        dao.insertParticipant(p)
        Assert.assertNotNull(dao.getParticipantById(3))
        dao.deleteParticipant(p)
        Assert.assertNull(dao.getParticipantById(3))
    }

    /**
     * Teste le remplacement d’un participant existant avec le même ID.
     */
    @Test
    fun insertReplaceOnSameId() = runBlocking {
        val p1 = Participant(participant_id = 10, nom = "Paul", budget = 100, distance = 8, temps_libre = 4, niveau_energie = NiveauEnergie.eleve, age = 22, participation_max_semaine = 2)
        val p2 = p1.copy(budget = 500, nom = "Paul Replacé")
        dao.insertParticipant(p1)
        dao.insertParticipant(p2)
        val get = dao.getParticipantById(10)
        Assert.assertEquals("Paul Replacé", get?.nom)
        Assert.assertEquals(500, get?.budget)
    }
}
