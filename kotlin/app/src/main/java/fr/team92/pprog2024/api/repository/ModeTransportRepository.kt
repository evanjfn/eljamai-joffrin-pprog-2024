package fr.team92.pprog2024.api.repository

import com.google.gson.Gson
import fr.team92.pprog2024.api.ModesTransportApi
import fr.team92.pprog2024.api.request.CreateModeTransportRequest
import fr.team92.pprog2024.api.request.UpdateModeTransportRequest
import fr.team92.pprog2024.data.dao.ModeTransportDao
import fr.team92.pprog2024.data.dao.PendingOpDao
import fr.team92.pprog2024.data.entities.ModeTransport
import fr.team92.pprog2024.data.entities.OpType
import fr.team92.pprog2024.data.entities.PendingOp
import java.io.IOException

class ModeTransportRepository(
    private val dao: ModeTransportDao,
    private val opDao: PendingOpDao,
    private val api: ModesTransportApi,
    private val gson: Gson
) {
    // Pull distants et merge local
    suspend fun pullAll() {
        val remotes = api.getAll()
        remotes.forEach {
            dao.insertModeTransport(ModeTransport(it.mode_transport_id, it.nom))
        }
    }

    // On essaye de push direct sinon on met en attente
    suspend fun add(nom: String) {
        val req = CreateModeTransportRequest(nom)
        try {
            val dto = api.create(req)
            dao.insertModeTransport(ModeTransport(dto.mode_transport_id, dto.nom))
        } catch (e: IOException) {
            opDao.insert(
                PendingOp(
                    opType = OpType.CREATE,
                    entityId = null,
                    payload = gson.toJson(req)
                )
            )
            dao.insertModeTransport(ModeTransport(0, nom))
        }
    }

    suspend fun update(mode: ModeTransport) {
        val req = UpdateModeTransportRequest(mode.nom)
        try {
            val dto = api.update(mode.mode_transport_id, req)
            dao.insertModeTransport(ModeTransport(dto.mode_transport_id, dto.nom))
        } catch (e: IOException) {
            opDao.insert(
                PendingOp(
                    opType = OpType.UPDATE,
                    entityId = mode.mode_transport_id,
                    payload = gson.toJson(req)
                )
            )
            dao.updateModeTransport(mode)
        }
    }

    suspend fun delete(mode: ModeTransport) {
        try {
            api.delete(mode.mode_transport_id)
            dao.deleteModeTransport(mode)
        } catch (e: IOException) {
            opDao.insert(
                PendingOp(
                    opType = OpType.DELETE,
                    entityId = mode.mode_transport_id,
                    payload = ""
                )
            )
            dao.deleteModeTransport(mode)
        }
    }

    // Quand le réseau revient
    suspend fun flushPending() {
        opDao.getAll().forEach { op ->
            try {
                when (op.opType) {
                    OpType.CREATE -> {
                        val req = gson.fromJson(op.payload, CreateModeTransportRequest::class.java)
                        val dto = api.create(req)
                        dao.insertModeTransport(ModeTransport(dto.mode_transport_id, dto.nom))
                    }
                    OpType.UPDATE -> {
                        val req = gson.fromJson(op.payload, UpdateModeTransportRequest::class.java)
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