package fr.team92.pprog2024.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import fr.team92.pprog2024.data.dao.ActivityDao
import fr.team92.pprog2024.data.dao.PersonDao
import fr.team92.pprog2024.data.entities.Activity
import fr.team92.pprog2024.data.entities.Person

/**
 * Création de la base de données locale avec Room pour stocker les données des personnes et des activités
 */
@Database(entities = [Person::class, Activity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    // Pour obtenir les DAO
    abstract fun personDao(): PersonDao
    abstract fun activityDao(): ActivityDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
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