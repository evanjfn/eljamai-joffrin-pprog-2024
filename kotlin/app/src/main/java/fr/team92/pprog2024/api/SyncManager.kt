package fr.team92.pprog2024.api

import fr.team92.pprog2024.api.repository.ModeTransportRepository
import fr.team92.pprog2024.api.repository.ActivityRepository
import fr.team92.pprog2024.api.repository.AllergieRepository
import fr.team92.pprog2024.api.repository.LangueRepository
import fr.team92.pprog2024.api.repository.ParticipantRepository
import fr.team92.pprog2024.api.repository.RegimeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

object SyncManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun start(
        languesRepo: LangueRepository,
        allergieRepo: AllergieRepository,
        modeTransportRepo: ModeTransportRepository,
        regimesRepo: RegimeRepository,
        activitiesRepo: ActivityRepository,
        participantRepo: ParticipantRepository,
    ) {
        scope.launch {
            while (isActive) {
                try {
                    languesRepo.flushPending()
                    languesRepo.pullAll()

                    allergieRepo.flushPending()
                    allergieRepo.pullAll()

                    modeTransportRepo.flushPending()
                    modeTransportRepo.pullAll()

                    regimesRepo.flushPending()
                    regimesRepo.pullAll()

                    activitiesRepo.flushPending()
                    activitiesRepo.pullAll()

                    participantRepo.flushPending()
                    participantRepo.pullAll()
                } catch (e: Exception) { }
                delay(10_000L)
            }
        }
    }

    fun stop() {
        scope.cancel()
    }
}