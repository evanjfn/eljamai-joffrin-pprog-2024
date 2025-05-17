import fr.team92.pprog2024.data.Converters
import fr.team92.pprog2024.data.entities.enums.*
import org.junit.Assert.*
import org.junit.Test

class ConvertersTest {
    private val converters = Converters()

    @Test fun testNiveauEnergieConverters() {
        NiveauEnergie.entries.forEach {
            val string = converters.fromNiveauEnergie(it)
            val back = converters.toNiveauEnergie(string)
            assertEquals(it, back)
        }
    }
    @Test fun testJourSemaineConverters() {
        JourSemaine.entries.forEach {
            val string = converters.fromJourSemaine(it)
            val back = converters.toJourSemaine(string)
            assertEquals(it, back)
        }
    }
    @Test fun testIntensiteConverters() {
        Intensite.entries.forEach {
            val string = converters.fromIntensite(it)
            val back = converters.toIntensite(string)
            assertEquals(it, back)
        }
    }
    @Test fun testLieuActiviteConverters() {
        LieuActivite.entries.forEach {
            val string = converters.fromLieuActivite(it)
            val back = converters.toLieuActivite(string)
            assertEquals(it, back)
        }
    }
}