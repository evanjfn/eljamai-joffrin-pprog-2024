package fr.team92.pprog2024

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.activity.viewModels
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.google.gson.Gson
import fr.team92.pprog2024.api.repository.ActivityRepository
import fr.team92.pprog2024.api.repository.AllergieRepository
import fr.team92.pprog2024.api.repository.LangueRepository
import fr.team92.pprog2024.api.repository.ModeTransportRepository
import fr.team92.pprog2024.api.repository.RegimeRepository
import fr.team92.pprog2024.api.RetrofitBuilder
import fr.team92.pprog2024.api.SyncManager
import fr.team92.pprog2024.api.repository.ParticipantRepository
import fr.team92.pprog2024.data.AppDatabase
import fr.team92.pprog2024.ui.screens.MainScreen
import fr.team92.pprog2024.viewmodel.ConsoleViewModel
import java.util.concurrent.TimeUnit

/**
 * Point d'entrée de l'application                              
 */
class MainActivity : ComponentActivity() {

    private val consoleViewModel by viewModels<ConsoleViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getInstance(this)
        val gson = Gson()

        val languesRepo = LangueRepository(
            dao = db.langueDao(),
            opDao = db.pendingOpDao(),
            api = RetrofitBuilder.languesApi,
            gson = gson
        )

        val allergiesRepo = AllergieRepository(
            dao = db.allergieDao(),
            opDao = db.pendingOpDao(),
            api = RetrofitBuilder.allergiesApi,
            gson = gson
        )

        val modesTransportRepo = ModeTransportRepository(
            dao = db.modeTransportDao(),
            opDao = db.pendingOpDao(),
            api = RetrofitBuilder.modesTransportApi,
            gson = gson
        )

        val regimesRepo = RegimeRepository(
            dao = db.regimeDao(),
            opDao = db.pendingOpDao(),
            api = RetrofitBuilder.regimesApi,
            gson = gson
        )

        val activitiesRepo = ActivityRepository(
            dao = db.activiteDao(),
            activiteAllergiesDao = db.activiteAllergiesDao(),
            activiteCreneauxDao = db.activiteCreneauxDao(),
            activiteLanguesDao = db.activiteLanguesDao(),
            activiteModesTransportDao = db.activiteModesTransportDao(),
            activiteRegimesDao = db.activiteRegimesDao(),
            opDao = db.pendingOpDao(),
            api = RetrofitBuilder.activitiesApi,
            gson = gson
        )

        val participantRepo = ParticipantRepository(
            dao = db.participantDao(),
            participantAllergiesDao = db.participantAllergiesDao(),
            participantDisponibilitesDao = db.participantDisponibilitesDao(),
            participantIncompatibilitesDao = db.participantIncompatibilitesDao(),
            participantLanguesDao = db.participantLanguesDao(),
            participantModesTransportDao = db.participantModesTransportDao(),
            participantPreferencesDao = db.participantPreferencesDao(),
            participantPrefAlimDao = db.participantPreferencesAlimentairesDao(),
            activitesPasseesDao = db.activitesPasseesDao(),
            opDao = db.pendingOpDao(),
            api = RetrofitBuilder.participantApi,
            gson = gson
        )

        SyncManager.start(languesRepo, allergiesRepo, modesTransportRepo, regimesRepo, activitiesRepo, participantRepo)

        setContent {
            MaterialTheme {
                MainScreen(consoleViewModel.messages)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        consoleViewModel.saveMessages()
    }
}