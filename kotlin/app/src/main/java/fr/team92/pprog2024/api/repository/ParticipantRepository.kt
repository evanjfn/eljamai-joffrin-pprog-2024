package fr.team92.pprog2024.api.repository

import com.google.gson.Gson
import fr.team92.pprog2024.api.ParticipantApi
import fr.team92.pprog2024.api.dto.ParticipantDto
import fr.team92.pprog2024.api.request.ParticipantRequest
import fr.team92.pprog2024.data.dao.ParticipantDao
import fr.team92.pprog2024.data.dao.PendingOpDao
import fr.team92.pprog2024.data.dao.joins.ActivitesPasseesDao
import fr.team92.pprog2024.data.dao.joins.ParticipantAllergiesDao
import fr.team92.pprog2024.data.dao.joins.ParticipantDisponibilitesDao
import fr.team92.pprog2024.data.dao.joins.ParticipantIncompatibilitesDao
import fr.team92.pprog2024.data.dao.joins.ParticipantLanguesDao
import fr.team92.pprog2024.data.dao.joins.ParticipantModesTransportDao
import fr.team92.pprog2024.data.dao.joins.ParticipantPreferencesAlimentairesDao
import fr.team92.pprog2024.data.dao.joins.ParticipantPreferencesDao
import fr.team92.pprog2024.data.entities.OpType
import fr.team92.pprog2024.data.entities.Participant
import fr.team92.pprog2024.data.entities.PendingOp
import fr.team92.pprog2024.data.entities.enums.JourSemaine
import fr.team92.pprog2024.data.entities.enums.NiveauEnergie
import fr.team92.pprog2024.data.entities.joins.ActivitesPassees
import fr.team92.pprog2024.data.entities.joins.ParticipantAllergies
import fr.team92.pprog2024.data.entities.joins.ParticipantDisponibilites
import fr.team92.pprog2024.data.entities.joins.ParticipantIncompatibilites
import fr.team92.pprog2024.data.entities.joins.ParticipantLangues
import fr.team92.pprog2024.data.entities.joins.ParticipantModesTransport
import fr.team92.pprog2024.data.entities.joins.ParticipantPreferences
import fr.team92.pprog2024.data.entities.joins.ParticipantPreferencesAlimentaires
import java.io.IOException

class ParticipantRepository(
    private val dao: ParticipantDao,
    private val participantAllergiesDao: ParticipantAllergiesDao,
    private val participantDisponibilitesDao: ParticipantDisponibilitesDao,
    private val participantIncompatibilitesDao: ParticipantIncompatibilitesDao,
    private val participantLanguesDao: ParticipantLanguesDao,
    private val participantModesTransportDao: ParticipantModesTransportDao,
    private val participantPreferencesDao: ParticipantPreferencesDao,
    private val participantPrefAlimDao: ParticipantPreferencesAlimentairesDao,
    private val activitesPasseesDao: ActivitesPasseesDao,
    private val opDao: PendingOpDao,
    private val api: ParticipantApi,
    private val gson: Gson
) {
    suspend fun pullAll() {
        api.getAll().forEach { dto ->
            pullSingle(dto)
        }
    }

    suspend fun add(request: ParticipantRequest) {
        try {
            api.create(request)
            pullAll()
        } catch (e: IOException) {
            opDao.insert(
                PendingOp(
                    opType = OpType.CREATE,
                    entityId = null,
                    payload = gson.toJson(request)
                )
            )
            val localId = dao.insertParticipant(
                Participant(
                    participant_id = 0,
                    nom = request.nom,
                    budget = request.budget,
                    distance = request.distance,
                    temps_libre = request.temps_libre,
                    niveau_energie = NiveauEnergie.valueOf(request.niveau_energie.lowercase()),
                    age = request.age,
                    participation_max_semaine = request.participation_max_semaine
                )
            )
            saveLocalJoins(localId.toInt(), request)
        }
    }

    suspend fun update(id: Int, request: ParticipantRequest) {
        try {
            api.update(id, request)
            pullAll()
        } catch (e: IOException) {
            opDao.insert(
                PendingOp(
                    opType = OpType.UPDATE,
                    entityId = id,
                    payload = gson.toJson(request)
                )
            )
            dao.updateParticipant(
                Participant(
                    participant_id = id,
                    nom = request.nom,
                    budget = request.budget,
                    distance = request.distance,
                    temps_libre = request.temps_libre,
                    niveau_energie = NiveauEnergie.valueOf(request.niveau_energie.uppercase()),
                    age = request.age,
                    participation_max_semaine = request.participation_max_semaine
                )
            )

            cleanLocalJoins(id)
            saveLocalJoins(id, request)
        }
    }

    suspend fun delete(participant: Participant) {
        try {
            api.delete(participant.participant_id)
            dao.deleteParticipant(participant)
        } catch (e: IOException) {
            opDao.insert(
                PendingOp(
                    opType = OpType.DELETE,
                    entityId = participant.participant_id,
                    payload = ""
                )
            )
            dao.deleteParticipant(participant)
        }
    }

    suspend fun flushPending() {
        opDao.getAll().forEach { op ->
            try {
                when (op.opType) {
                    OpType.CREATE -> {
                        val req = gson.fromJson(op.payload, ParticipantRequest::class.java)
                        api.create(req)
                    }
                    OpType.UPDATE -> {
                        val req = gson.fromJson(op.payload, ParticipantRequest::class.java)
                        api.update(op.entityId!!, req)
                    }
                    OpType.DELETE -> {
                        api.delete(op.entityId!!)
                    }
                }
                opDao.delete(op)
            } catch (_: IOException) { }
        }
    }

    private suspend fun pullSingle(dto: ParticipantDto) {
        dao.insertParticipant(
            Participant(
                participant_id = dto.participant_id,
                nom = dto.nom,
                budget = dto.budget,
                distance = dto.distance,
                temps_libre = dto.temps_libre,
                niveau_energie = NiveauEnergie.valueOf(dto.niveau_energie.lowercase()),
                age = dto.age,
                participation_max_semaine = dto.participation_max_semaine
            )
        )

        cleanLocalJoins(dto.participant_id)
        saveLocalJoins(dto.participant_id, ParticipantRequest(
            nom = dto.nom,
            budget = dto.budget,
            distance = dto.distance,
            temps_libre = dto.temps_libre,
            niveau_energie = dto.niveau_energie,
            age = dto.age,
            participation_max_semaine = dto.participation_max_semaine,
            pref_alimentaires = dto.pref_alimentaires.orEmpty(),
            allergies = dto.allergies.orEmpty(),
            modes_transport = dto.modes_transport.orEmpty(),
            langues = dto.langues.orEmpty(),
            disponibilites = dto.disponibilites.orEmpty(),
            incompatibles = dto.incompatibles.orEmpty(),
            preferences = dto.preferences.orEmpty(),
            activites_passees = dto.activites_passees.orEmpty()
        ))
    }

    private suspend fun cleanLocalJoins(id: Int) {
        participantPrefAlimDao.deleteAllPreferencesAlimentairesForParticipant(id)
        participantAllergiesDao.deleteAllergiesForParticipant(id)
        participantModesTransportDao.deleteAllForParticipant(id)
        participantLanguesDao.deleteAllForParticipant(id)
        participantDisponibilitesDao.clearDisponibilitesForParticipant(id)
        participantIncompatibilitesDao.clearIncompatibilites(id)
        participantPreferencesDao.clearPreferences(id)
        activitesPasseesDao.deleteAllActivitesPasseesForParticipant(id)
    }

    private suspend fun saveLocalJoins(id: Int, req: ParticipantRequest) {
        req.pref_alimentaires.orEmpty().forEach { participantPrefAlimDao.insert(ParticipantPreferencesAlimentaires(id, it)) }
        req.allergies.orEmpty().forEach { participantAllergiesDao.insert(ParticipantAllergies(id, it)) }
        req.modes_transport.orEmpty().forEach { participantModesTransportDao.insert(ParticipantModesTransport(id, it)) }
        req.langues.orEmpty().forEach { participantLanguesDao.insert(ParticipantLangues(id, it)) }
        req.disponibilites.orEmpty().forEach { participantDisponibilitesDao.insert(ParticipantDisponibilites(id, JourSemaine.valueOf(it.lowercase()))) }
        req.incompatibles.orEmpty().forEach { if (it != id) participantIncompatibilitesDao.insert(ParticipantIncompatibilites(id, it)) }
        req.preferences.orEmpty().forEach { participantPreferencesDao.insert(ParticipantPreferences(id, it)) }
        req.activites_passees.orEmpty().forEach { activitesPasseesDao.insert(ActivitesPassees(id, it)) }
    }
}