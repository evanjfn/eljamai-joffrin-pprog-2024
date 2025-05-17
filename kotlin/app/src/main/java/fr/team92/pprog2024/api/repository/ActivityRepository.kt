package fr.team92.pprog2024.api.repository

import com.google.gson.Gson
import fr.team92.pprog2024.api.ActivitiesApi
import fr.team92.pprog2024.api.dto.ActivityDto
import fr.team92.pprog2024.api.request.ActivityRequest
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

    suspend fun add(request: ActivityRequest) {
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
            val localId = dao.insertActivite(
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
            saveLocalJoins(localId.toInt(), request)
        }
    }

    suspend fun update(id: Int, request: ActivityRequest) {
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
            dao.insertActivite(
                Activite(
                    activite_id = id,
                    nom = request.nom,
                    prix = request.prix,
                    priorite = request.priorite,
                    duree = request.duree,
                    intensite = Intensite.valueOf(request.intensite.uppercase()),
                    lieu = LieuActivite.valueOf(request.lieu.uppercase()),
                    energie_min = NiveauEnergie.valueOf(request.energie_min.uppercase()),
                    distance_moyenne = request.distance_moyenne,
                    participation_max_pers = request.participation_max_pers,
                    age_min = request.age_min
                )
            )
            // On refresh les jointures
            cleanLocalJoins(id)
            saveLocalJoins(id, request)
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
                        val req = gson.fromJson(op.payload, ActivityRequest::class.java)
                        val dto = api.create(req)
                        pullSingle(dto)
                    }
                    OpType.UPDATE -> {
                        val req = gson.fromJson(op.payload, ActivityRequest::class.java)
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

        cleanLocalJoins(dto.activite_id)

        saveLocalJoins(dto.activite_id, ActivityRequest(
            nom = dto.nom,
            prix = dto.prix,
            priorite = dto.priorite,
            duree = dto.duree,
            intensite = dto.intensite,
            lieu = dto.lieu,
            energie_min = dto.energie_min,
            distance_moyenne = dto.distance_moyenne,
            participation_max_pers = dto.participation_max_pers,
            age_min = dto.age_min,
            langues = dto.langues.orEmpty(),
            regimes = dto.regimes.orEmpty(),
            allergies = dto.allergies.orEmpty(),
            modes_transport = dto.modes_transport.orEmpty(),
            creneaux = dto.creneaux.orEmpty()
        ))
    }

    private suspend fun cleanLocalJoins(activiteId: Int) {
        activiteLanguesDao.clearLangues(activiteId)
        activiteRegimesDao.clearRegimes(activiteId)
        activiteAllergiesDao.clearAllergies(activiteId)
        activiteModesTransportDao.clearModesTransport(activiteId)
        activiteCreneauxDao.clearCreneaux(activiteId)
    }

    private suspend fun saveLocalJoins(
        activiteId: Int,
        request: ActivityRequest
    ) {
        request.langues.orEmpty().forEach { langId ->
            activiteLanguesDao.insert(ActiviteLangues(activiteId, langId))
        }
        request.regimes.orEmpty().forEach { regId ->
            activiteRegimesDao.insert(ActiviteRegimes(activiteId, regId))
        }
        request.allergies.orEmpty().forEach { allId ->
            activiteAllergiesDao.insert(ActiviteAllergies(activiteId, allId))
        }
        request.modes_transport.orEmpty().forEach { modeId ->
            activiteModesTransportDao.insert(ActiviteModesTransport(activiteId, modeId))
        }
        request.creneaux.orEmpty().forEach { jour ->
            val jourEnum = JourSemaine.valueOf(jour.lowercase())
            activiteCreneauxDao.insert(ActiviteCreneaux(activiteId, jourEnum))
        }
    }
}