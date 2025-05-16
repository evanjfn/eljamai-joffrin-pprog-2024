package fr.team92.pprog2024.api.repository

import com.google.gson.Gson
import fr.team92.pprog2024.api.RegimesApi
import fr.team92.pprog2024.api.request.CreateRegimeRequest
import fr.team92.pprog2024.api.request.UpdateRegimeRequest
import fr.team92.pprog2024.data.dao.PendingOpDao
import fr.team92.pprog2024.data.dao.RegimeDao
import fr.team92.pprog2024.data.entities.OpType
import fr.team92.pprog2024.data.entities.PendingOp
import fr.team92.pprog2024.data.entities.Regime
import java.io.IOException

class RegimeRepository(
    private val dao: RegimeDao,
    private val opDao: PendingOpDao,
    private val api: RegimesApi,
    private val gson: Gson
) {
    // Pull distants et merge local
    suspend fun pullAll() {
        val remotes = api.getAll()
        remotes.forEach {
            dao.insertRegime(Regime(it.regime_id, it.nom))
        }
    }

    // On essaye de push direct sinon on met en attente
    suspend fun add(nom: String) {
        val req = CreateRegimeRequest(nom)
        try {
            val dto = api.create(req)
            dao.insertRegime(Regime(dto.regime_id, dto.nom))
        } catch (e: IOException) {
            opDao.insert(
                PendingOp(
                    opType = OpType.CREATE,
                    entityId = null,
                    payload = gson.toJson(req)
                )
            )
            dao.insertRegime(Regime(0, nom))
        }
    }

    suspend fun update(regime: Regime) {
        val req = UpdateRegimeRequest(regime.nom)
        try {
            val dto = api.update(regime.regime_id, req)
            dao.insertRegime(Regime(dto.regime_id, dto.nom))
        } catch (e: IOException) {
            opDao.insert(
                PendingOp(
                    opType = OpType.UPDATE,
                    entityId = regime.regime_id,
                    payload = gson.toJson(req)
                )
            )
            dao.updateRegime(regime)
        }
    }

    suspend fun delete(regime: Regime) {
        try {
            api.delete(regime.regime_id)
            dao.deleteRegime(regime)
        } catch (e: IOException) {
            opDao.insert(
                PendingOp(
                    opType = OpType.DELETE,
                    entityId = regime.regime_id,
                    payload = ""
                )
            )
            dao.deleteRegime(regime)
        }
    }

    // Quand le réseau revient
    suspend fun flushPending() {
        opDao.getAll().forEach { op ->
            try {
                when (op.opType) {
                    OpType.CREATE -> {
                        val req = gson.fromJson(op.payload, CreateRegimeRequest::class.java)
                        val dto = api.create(req)
                        dao.insertRegime(Regime(dto.regime_id, dto.nom))
                    }
                    OpType.UPDATE -> {
                        val req = gson.fromJson(op.payload, UpdateRegimeRequest::class.java)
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