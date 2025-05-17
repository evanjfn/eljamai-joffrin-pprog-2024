package fr.team92.pprog2024.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context

import fr.team92.pprog2024.data.entities.*
import fr.team92.pprog2024.data.entities.joins.*
import fr.team92.pprog2024.data.dao.*
import fr.team92.pprog2024.data.dao.joins.*

/**
 * Création de la base de données locale avec Room pour stocker les données des participants et des activités
 */
@Database(
    entities = [
        PendingOp::class,
        Participant::class,
        Regime::class,
        Allergie::class,
        ModeTransport::class,
        Langue::class,
        Activite::class,
        ParticipantDisponibilites::class,
        ParticipantIncompatibilites::class,
        ParticipantPreferences::class,
        ParticipantPreferencesAlimentaires::class,
        ParticipantAllergies::class,
        ParticipantModesTransport::class,
        ParticipantLangues::class,
        ActivitesPassees::class,
        ActiviteCreneaux::class,
        ActiviteAllergies::class,
        ActiviteRegimes::class,
        ActiviteModesTransport::class,
        ActiviteLangues::class
    ],
    version = 7,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun participantDao(): ParticipantDao
    abstract fun regimeDao(): RegimeDao
    abstract fun allergieDao(): AllergieDao
    abstract fun modeTransportDao(): ModeTransportDao
    abstract fun langueDao(): LangueDao
    abstract fun activiteDao(): ActiviteDao
    abstract fun participantDisponibilitesDao(): ParticipantDisponibilitesDao
    abstract fun participantIncompatibilitesDao(): ParticipantIncompatibilitesDao
    abstract fun participantPreferencesDao(): ParticipantPreferencesDao
    abstract fun participantPreferencesAlimentairesDao(): ParticipantPreferencesAlimentairesDao
    abstract fun participantAllergiesDao(): ParticipantAllergiesDao
    abstract fun participantModesTransportDao(): ParticipantModesTransportDao
    abstract fun participantLanguesDao(): ParticipantLanguesDao
    abstract fun activitesPasseesDao(): ActivitesPasseesDao
    abstract fun activiteCreneauxDao(): ActiviteCreneauxDao
    abstract fun activiteAllergiesDao(): ActiviteAllergiesDao
    abstract fun activiteRegimesDao(): ActiviteRegimesDao
    abstract fun activiteModesTransportDao(): ActiviteModesTransportDao
    abstract fun activiteLanguesDao(): ActiviteLanguesDao
    abstract fun pendingOpDao(): PendingOpDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}