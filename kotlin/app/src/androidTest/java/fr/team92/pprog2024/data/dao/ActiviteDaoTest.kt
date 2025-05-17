package fr.team92.pprog2024.data.dao

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.data.entities.Activite
import fr.team92.pprog2024.data.entities.enums.*
import kotlinx.coroutines.runBlocking
import org.junit.*

/**
 * Test unitaire pour ActiviteDao avec une base de données Room en mémoire.
 */
class ActiviteDaoTest {

    // Permet d’exécuter les LiveData instantanément
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var db: AppDatabase
    private lateinit var dao: ActiviteDao

    /**
     * Initialise une base de données en mémoire avant chaque test.
     */
    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries() // Permet d'exécuter les requêtes sur le thread principal pour les tests
            .build()
        dao = db.activiteDao()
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
        val act = Activite(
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
        dao.insertActivite(act)
        val get = dao.getById(1)
        Assert.assertNotNull(get)
        Assert.assertEquals(act.nom, get?.nom)
        Assert.assertEquals(act.prix, get?.prix)
    }

    /**
     * Teste la mise à jour d’une activité existante.
     */
    @Test
    fun updateActivite() = runBlocking {
        val act = Activite(
            activite_id = 2,
            nom = "bowling",
            prix = 20,
            priorite = 1,
            duree = 2,
            intensite = Intensite.moyen,
            lieu = LieuActivite.exterieur,
            energie_min = NiveauEnergie.moyen,
            distance_moyenne = 7,
            participation_max_pers = 3,
            age_min = 10
        )
        dao.insertActivite(act)
        val updated = act.copy(prix = 99, nom = "bowlingPro")
        dao.updateActivite(updated)
        val get = dao.getById(2)
        Assert.assertEquals(99, get?.prix)
        Assert.assertEquals("bowlingPro", get?.nom)
    }

    /**
     * Teste la suppression d’une activité.
     */
    @Test
    fun deleteActivite() = runBlocking {
        val act = Activite(
            activite_id = 3,
            nom = "test",
            prix = 5,
            priorite = 1,
            duree = 1,
            intensite = Intensite.actif,
            lieu = LieuActivite.interieur,
            energie_min = NiveauEnergie.eleve,
            distance_moyenne = 2,
            participation_max_pers = 1,
            age_min = 8
        )
        dao.insertActivite(act)
        Assert.assertNotNull(dao.getById(3))
        dao.deleteActivite(act)
        Assert.assertNull(dao.getById(3))
    }

    /**
     * Teste le remplacement d'une activité existante avec le même ID.
     */
    @Test
    fun insertReplaceOnSameId() = runBlocking {
        val act1 = Activite(activite_id = 20, nom = "foot", prix = 10, priorite = 1, duree = 2, intensite = Intensite.actif, lieu = LieuActivite.exterieur, energie_min = NiveauEnergie.faible, distance_moyenne = 4, participation_max_pers = 10, age_min = 12)
        val act2 = act1.copy(prix = 42, nom = "foot update")
        dao.insertActivite(act1)
        dao.insertActivite(act2) // doit remplacer l'activité existante
        val get = dao.getById(20)
        Assert.assertEquals("foot update", get?.nom)
        Assert.assertEquals(42, get?.prix)
    }
}
