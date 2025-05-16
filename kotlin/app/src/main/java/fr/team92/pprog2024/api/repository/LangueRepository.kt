package fr.team92.pprog2024.api.repository

import com.google.gson.Gson
import fr.team92.pprog2024.api.LanguesApi
import fr.team92.pprog2024.api.request.CreateLangueRequest
import fr.team92.pprog2024.api.request.UpdateLangueRequest
import fr.team92.pprog2024.data.dao.LangueDao
import fr.team92.pprog2024.data.dao.PendingOpDao
import fr.team92.pprog2024.data.entities.Langue
import fr.team92.pprog2024.data.entities.OpType
import fr.team92.pprog2024.data.entities.PendingOp
import java.io.IOException

class LangueRepository(
    private val dao: LangueDao,
    private val opDao: PendingOpDao,
    private val api: LanguesApi,
    private val gson: Gson
) {
    // Pull distants et merge local
    suspend fun pullAll() {
        val remotes = api.getAll()
        remotes.forEach {
            dao.insertLangue(Langue(it.langue_id, it.nom))
        }
    }

    // On essaye de push direct sinon on met en attente
    suspend fun add(nom: String) {
        val req = CreateLangueRequest(nom)
        try {
            val dto = api.create(req)
            dao.insertLangue(Langue(dto.langue_id, dto.nom))
        } catch (e: IOException) {
            opDao.insert(
                PendingOp(
                    opType = OpType.CREATE,
                    entityId = null,
                    payload = gson.toJson(req)
                )
            )
            dao.insertLangue(Langue(0, nom))
        }
    }

    suspend fun update(langue: Langue) {
        val req = UpdateLangueRequest(langue.nom)
        try {
            val dto = api.update(langue.langue_id, req)
            dao.insertLangue(Langue(dto.langue_id, dto.nom))
        } catch (e: IOException) {
            opDao.insert(
                PendingOp(
                    opType = OpType.UPDATE,
                    entityId = langue.langue_id,
                    payload = gson.toJson(req)
                )
            )
            dao.updateLangue(langue)
        }
    }

    suspend fun delete(langue: Langue) {
        try {
            api.delete(langue.langue_id)
            dao.deleteLangue(langue)
        } catch (e: IOException) {
            opDao.insert(
                PendingOp(
                    opType = OpType.DELETE,
                    entityId = langue.langue_id,
                    payload = ""
                )
            )
            dao.deleteLangue(langue)
        }
    }

    // Quand le réseau revient
    suspend fun flushPending() {
        opDao.getAll().forEach { op ->
            try {
                when (op.opType) {
                    OpType.CREATE -> {
                        val req = gson.fromJson(op.payload, CreateLangueRequest::class.java)
                        val dto = api.create(req)
                        dao.insertLangue(Langue(dto.langue_id, dto.nom))
                    }
                    OpType.UPDATE -> {
                        val req = gson.fromJson(op.payload, UpdateLangueRequest::class.java)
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