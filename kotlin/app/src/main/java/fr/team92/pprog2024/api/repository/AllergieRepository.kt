package fr.team92.pprog2024.api.repository

import com.google.gson.Gson
import fr.team92.pprog2024.api.AllergiesApi
import fr.team92.pprog2024.api.request.CreateAllergieRequest
import fr.team92.pprog2024.api.request.UpdateAllergieRequest
import fr.team92.pprog2024.data.dao.AllergieDao
import fr.team92.pprog2024.data.dao.PendingOpDao
import fr.team92.pprog2024.data.entities.Allergie
import fr.team92.pprog2024.data.entities.OpType
import fr.team92.pprog2024.data.entities.PendingOp
import java.io.IOException

class AllergieRepository(
    private val dao: AllergieDao,
    private val opDao: PendingOpDao,
    private val api: AllergiesApi,
    private val gson: Gson
) {
    // Pull distants et merge local
    suspend fun pullAll() {
        val remotes = api.getAll()
        remotes.forEach {
            dao.insertAllergie(Allergie(it.allergie_id, it.nom))
        }
    }

    // On essaye de push direct sinon on met en attente
    suspend fun add(nom: String) {
        val req = CreateAllergieRequest(nom)
        try {
            val dto = api.create(req)
            dao.insertAllergie(Allergie(dto.allergie_id, dto.nom))
        } catch (e: IOException) {
            opDao.insert(
                PendingOp(
                    opType = OpType.CREATE,
                    entityId = null,
                    payload = gson.toJson(req)
                )
            )
            dao.insertAllergie(Allergie(0, nom))
        }
    }

    suspend fun update(allergie: Allergie) {
        val req = UpdateAllergieRequest(allergie.nom)
        try {
            val dto = api.update(allergie.allergie_id, req)
            dao.insertAllergie(Allergie(dto.allergie_id, dto.nom))
        } catch (e: IOException) {
            opDao.insert(
                PendingOp(
                    opType = OpType.UPDATE,
                    entityId = allergie.allergie_id,
                    payload = gson.toJson(req)
                )
            )
            dao.updateAllergie(allergie)
        }
    }

    suspend fun delete(allergie: Allergie) {
        try {
            api.delete(allergie.allergie_id)
            dao.deleteAllergie(allergie)
        } catch (e: IOException) {
            opDao.insert(
                PendingOp(
                    opType = OpType.DELETE,
                    entityId = allergie.allergie_id,
                    payload = ""
                )
            )
            dao.deleteAllergie(allergie)
        }
    }

    // Quand le réseau revient
    suspend fun flushPending() {
        opDao.getAll().forEach { op ->
            try {
                when (op.opType) {
                    OpType.CREATE -> {
                        val req = gson.fromJson(op.payload, CreateAllergieRequest::class.java)
                        val dto = api.create(req)
                        dao.insertAllergie(Allergie(dto.allergie_id, dto.nom))
                    }
                    OpType.UPDATE -> {
                        val req = gson.fromJson(op.payload, UpdateAllergieRequest::class.java)
                        api.update(op.entityId!!, req)
                    }
                    OpType.DELETE -> {
                        api.delete(op.entityId!!)
                    }
                }
                opDao.delete(op)
            } catch (_: IOException) { /* on retente plus tard */ }
        }
    }
}