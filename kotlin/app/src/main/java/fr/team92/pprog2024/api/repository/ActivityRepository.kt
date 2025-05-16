package fr.team92.pprog2024.api.repository

import com.google.gson.Gson
import fr.team92.pprog2024.api.ActivitiesApi
import fr.team92.pprog2024.api.dto.ActivityDto
import fr.team92.pprog2024.api.request.CreateActivityRequest
import fr.team92.pprog2024.api.request.UpdateActivityRequest
import fr.team92.pprog2024.data.dao.ActiviteDao
import fr.team92.pprog2024.data.dao.PendingOpDao
import fr.team92.pprog2024.data.dao.joins.ActiviteAllergiesDao
import fr.team92.pprog2024.data.dao.joins.ActiviteCreneauxDao
import fr.team92.pprog2024.data.dao.joins.ActiviteLanguesDao
import fr.team92.pprog2024.data.dao.joins.ActiviteModesTransportDao
import fr.team92.pprog2024.data.dao.joins.ActiviteRegimesDao
import fr.team92.pprog2024.data.entities.Activite
import fr.team92.pprog2024.data.entities.OpType
import fr.team92.pprog2024.data.entities.PendingOp
import fr.team92.pprog2024.data.entities.enums.Intensite
import fr.team92.pprog2024.data.entities.enums.JourSemaine
import fr.team92.pprog2024.data.entities.enums.LieuActivite
import fr.team92.pprog2024.data.entities.enums.NiveauEnergie
import fr.team92.pprog2024.data.entities.joins.ActiviteAllergies
import fr.team92.pprog2024.data.entities.joins.ActiviteCreneaux
import fr.team92.pprog2024.data.entities.joins.ActiviteLangues
import fr.team92.pprog2024.data.entities.joins.ActiviteModesTransport
import fr.team92.pprog2024.data.entities.joins.ActiviteRegimes
import java.io.IOException

class ActivityRepository(
    private val dao: ActiviteDao,
    private val activiteAllergiesDao: ActiviteAllergiesDao,
    private val activiteCreneauxDao: ActiviteCreneauxDao,
    private val activiteLanguesDao: ActiviteLanguesDao,
    private val activiteModesTransportDao: ActiviteModesTransportDao,
    private val activiteRegimesDao: ActiviteRegimesDao,
    private val opDao: PendingOpDao,
    private val api: ActivitiesApi,
    private val gson: Gson
) {
    suspend fun pullAll() {
        api.getAll().forEach { dto ->
            pullSingle(dto)
        }
    }

    suspend fun add(request: CreateActivityRequest) {
        try {
            val dto = api.create(request)
            pullAll()
        } catch (e: IOException) {
            opDao.insert(
                PendingOp(
                    opType = OpType.CREATE,
                    entityId = null,
                    payload = gson.toJson(request)
                )
            )
            dao.insertActivite(
                Activite(
                    activite_id = 0,
                    nom = request.nom,
                    prix = request.prix,
                    priorite = request.priorite,
                    duree = request.duree,
                    intensite = Intensite.valueOf(request.intensite.lowercase()),
                    lieu = LieuActivite.valueOf(request.lieu.lowercase()),
                    energie_min = NiveauEnergie.valueOf(request.energie_min.lowercase()),
                    distance_moyenne = request.distance_moyenne,
                    participation_max_pers = request.participation_max_pers,
                    age_min = request.age_min
                )
            )
        }
    }

    suspend fun update(activity: Activite) {
        val request = UpdateActivityRequest(
            nom = activity.nom,
            prix = activity.prix,
            priorite = activity.priorite,
            duree = activity.duree,
            intensite = activity.intensite.name.lowercase(),
            lieu = activity.lieu.name.lowercase(),
            energie_min = activity.energie_min.name.lowercase(),
            distance_moyenne = activity.distance_moyenne,
            participation_max_pers = activity.participation_max_pers,
            age_min = activity.age_min,
            langues = activiteLanguesDao.getLanguesForActivite(activity.activite_id)
                .map { it.langue_id },
            regimes = activiteRegimesDao.getByActivite(activity.activite_id).map { it.regime_id },
            allergies = activiteAllergiesDao.getByActivite(activity.activite_id)
                .map { it.allergie_id },
            modes_transport = activiteModesTransportDao.getByActivite(activity.activite_id)
                .map { it.mode_transport_id },
            creneaux = activiteCreneauxDao.getByActivite(activity.activite_id)
                .map { it.jour.name.lowercase() }
        )
        try {
            api.update(activity.activite_id, request)
            pullAll()
        } catch (e: IOException) {
            opDao.insert(
                PendingOp(
                    opType = OpType.UPDATE,
                    entityId = activity.activite_id,
                    payload = gson.toJson(request)
                )
            )
            dao.insertActivite(activity)
        }
    }

    suspend fun delete(activity: Activite) {
        try {
            api.delete(activity.activite_id)
            dao.deleteActivite(activity)
        } catch (e: IOException) {
            opDao.insert(
                PendingOp(
                    opType = OpType.DELETE,
                    entityId = activity.activite_id,
                    payload = ""
                )
            )
            dao.deleteActivite(activity)
        }
    }

    suspend fun flushPending() {
        opDao.getAll().forEach { op ->
            try {
                when (op.opType) {
                    OpType.CREATE -> {
                        val req = gson.fromJson(op.payload, CreateActivityRequest::class.java)
                        val dto = api.create(req)
                        pullSingle(dto)
                    }
                    OpType.UPDATE -> {
                        val req = gson.fromJson(op.payload, UpdateActivityRequest::class.java)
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

    private suspend fun pullSingle(dto: ActivityDto) {
        dao.insertActivite(
            Activite(
                activite_id = dto.activite_id,
                nom = dto.nom,
                prix = dto.prix,
                priorite = dto.priorite,
                duree = dto.duree,
                intensite = Intensite.valueOf(dto.intensite.lowercase()),
                lieu = LieuActivite.valueOf(dto.lieu.lowercase()),
                energie_min = NiveauEnergie.valueOf(dto.energie_min.lowercase()),
                distance_moyenne = dto.distance_moyenne,
                participation_max_pers = dto.participation_max_pers,
                age_min = dto.age_min
            )
        )

        activiteLanguesDao.clearLangues(dto.activite_id)
        activiteRegimesDao.clearRegimes(dto.activite_id)
        activiteAllergiesDao.clearAllergies(dto.activite_id)
        activiteModesTransportDao.clearModesTransport(dto.activite_id)
        activiteCreneauxDao.clearCreneaux(dto.activite_id)

        dto.langues.orEmpty().forEach { langId ->
            activiteLanguesDao.insert(ActiviteLangues(dto.activite_id, langId))
        }
        dto.regimes.orEmpty().forEach { regId ->
            activiteRegimesDao.insert(ActiviteRegimes(dto.activite_id, regId))
        }
        dto.allergies.orEmpty().forEach { allId ->
            activiteAllergiesDao.insert(ActiviteAllergies(dto.activite_id, allId))
        }
        dto.modes_transport.orEmpty().forEach { modeId ->
            activiteModesTransportDao.insert(ActiviteModesTransport(dto.activite_id, modeId))
        }
        dto.creneaux.orEmpty().forEach { jour ->
            val jourEnum = JourSemaine.valueOf(jour.lowercase())
            activiteCreneauxDao.insert(ActiviteCreneaux(dto.activite_id, jourEnum))
        }
    }
}