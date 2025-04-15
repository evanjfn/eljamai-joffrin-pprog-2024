package fr.team92.pprog2024.data

import androidx.room.TypeConverter
import fr.team92.pprog2024.data.entities.enums.Intensite
import fr.team92.pprog2024.data.entities.enums.JourSemaine
import fr.team92.pprog2024.data.entities.enums.LieuActivite
import fr.team92.pprog2024.data.entities.enums.NiveauEnergie

/**
 * Converters pour Room afin de stocker des enums dans la base de données
 */
class Converters {

    // NiveauEnergie
    @TypeConverter
    fun fromNiveauEnergie(value: NiveauEnergie): String = value.name

    @TypeConverter
    fun toNiveauEnergie(value: String): NiveauEnergie = NiveauEnergie.valueOf(value)

    // JourSemaine
    @TypeConverter
    fun fromJourSemaine(value: JourSemaine): String = value.name

    @TypeConverter
    fun toJourSemaine(value: String): JourSemaine = JourSemaine.valueOf(value)

    // Intensite
    @TypeConverter
    fun fromIntensite(value: Intensite): String = value.name

    @TypeConverter
    fun toIntensite(value: String): Intensite = Intensite.valueOf(value)

    // LieuActivite
    @TypeConverter
    fun fromLieuActivite(value: LieuActivite): String = value.name

    @TypeConverter
    fun toLieuActivite(value: String): LieuActivite = LieuActivite.valueOf(value)
}