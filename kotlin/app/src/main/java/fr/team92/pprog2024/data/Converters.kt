package fr.team92.pprog2024.data

import androidx.room.TypeConverter
import fr.team92.pprog2024.data.entities.IntensiteActivite
import fr.team92.pprog2024.data.entities.LieuActivite
import fr.team92.pprog2024.data.entities.NiveauEnergie

/**
 * Converters pour Room afin de stocker des enums dans la base de données
 */
class Converters {

    // Converters pour NiveauEnergie
    @TypeConverter
    fun fromNiveauEnergie(value: NiveauEnergie): String = value.name

    @TypeConverter
    fun toNiveauEnergie(value: String): NiveauEnergie = NiveauEnergie.valueOf(value)

    // Converters pour IntensiteActivite
    @TypeConverter
    fun fromIntensiteActivite(value: IntensiteActivite): String = value.name

    @TypeConverter
    fun toIntensiteActivite(value: String): IntensiteActivite = IntensiteActivite.valueOf(value)

    // Converters pour LieuActivite
    @TypeConverter
    fun fromLieuActivite(value: LieuActivite): String = value.name

    @TypeConverter
    fun toLieuActivite(value: String): LieuActivite = LieuActivite.valueOf(value)
}