/**
 * @file participantsController.js
 * @brief Contrôleur pour la gestion des participants et leurs relations
 */

const pool = require("../config/db");

/**
 * Récupère et retourne tous les participants actifs (non supprimés)
 */
const getAllParticipants = async (req, res) => {
    try {
        const result = await pool.query(
            `SELECT participant_id, nom, budget, distance, temps_libre AS "tempsLibere",
                    niveau_energie AS "niveauEnergie", age, participation_max_semaine AS "participationMaxSemaine",
                    updated_at AS "updatedAt"
             FROM Participant
             WHERE deleted_at IS NULL`
        );
        res.json(result.rows);
    } catch (err) {
        console.error("Erreur lors de la récupération des participants :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Récupère un participant précis par son ID (si non supprimé)
 */
const getParticipantById = async (req, res) => {
    const { id } = req.params;
    try {
        const result = await pool.query(
            `SELECT participant_id, nom, budget, distance, temps_libre AS "tempsLibere",
                    niveau_energie AS "niveauEnergie", age, participation_max_semaine AS "participationMaxSemaine",
                    updated_at AS "updatedAt"
             FROM Participant
             WHERE participant_id = $1 AND deleted_at IS NULL`,
            [id]
        );
        if (result.rows.length === 0) return res.status(404).send("Participant non trouvé");
        res.json(result.rows[0]);
    } catch (err) {
        console.error("Erreur lors de la récupération du participant :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Crée un participant et insère ses relations
 */
const createParticipant = async (req, res) => {
    const client = await pool.connect();
    try {
        await client.query("BEGIN");

        const {
            nom, budget, distance, temps_libre, niveau_energie, age, participation_max_semaine,
            regimes = [], allergies = [], modes_transport = [], langues = [],
            disponibilites = [], incompatibles = [], preferences = []
        } = req.body;

        const insertMain = await client.query(
            `INSERT INTO Participant
               (nom, budget, distance, temps_libre, niveau_energie, age, participation_max_semaine)
             VALUES ($1,$2,$3,$4,$5,$6,$7)
             RETURNING participant_id, nom, budget, distance, temps_libre AS "tempsLibere",
                       niveau_energie AS "niveauEnergie", age, participation_max_semaine AS "participationMaxSemaine",
                       updated_at AS "updatedAt", deleted_at AS "deletedAt", false AS "isDeleted"`,
            [nom, budget, distance, temps_libre, niveau_energie, age, participation_max_semaine]
        );

        const participant = insertMain.rows[0];
        const pId = participant.participant_id;

        for (const r of regimes)
            await client.query(
                `INSERT INTO ParticipantPreferencesAlimentaires (participant_id, regime_id)
                   VALUES ($1,$2) ON CONFLICT DO NOTHING`,
                [pId, r]
            );
        for (const a of allergies)
            await client.query(
                `INSERT INTO ParticipantAllergies (participant_id, allergie_id)
                   VALUES ($1,$2) ON CONFLICT DO NOTHING`,
                [pId, a]
            );
        for (const m of modes_transport)
            await client.query(
                `INSERT INTO ParticipantModesTransport (participant_id, mode_transport_id)
                   VALUES ($1,$2) ON CONFLICT DO NOTHING`,
                [pId, m]
            );
        for (const l of langues)
            await client.query(
                `INSERT INTO ParticipantLangues (participant_id, langue_id)
                   VALUES ($1,$2) ON CONFLICT DO NOTHING`,
                [pId, l]
            );
        for (const d of disponibilites)
            await client.query(
                `INSERT INTO ParticipantDisponibilites (participant_id, jour)
                   VALUES ($1,$2) ON CONFLICT DO NOTHING`,
                [pId, d]
            );
        for (const i of incompatibles)
            if (i !== pId)
                await client.query(
                    `INSERT INTO ParticipantIncompatibilites (p1_id, p2_id)
                       VALUES ($1,$2) ON CONFLICT DO NOTHING`,
                    [pId, i]
                );
        for (const pref of preferences)
            await client.query(
                `INSERT INTO ParticipantPreferences (participant_id, activite_id)
                   VALUES ($1,$2) ON CONFLICT DO NOTHING`,
                [pId, pref]
            );

        await client.query("COMMIT");
        res.status(201).json(participant);
    } catch (err) {
        await client.query("ROLLBACK");
        console.error("Erreur lors de la création du participant :", err.message);
        res.status(500).send("Erreur interne du serveur");
    } finally {
        client.release();
    }
};

/**
 * Met à jour un participant et ses relations
 */
const updateParticipant = async (req, res) => {
    const client = await pool.connect();
    const { id } = req.params;
    try {
        await client.query("BEGIN");

        const {
            nom, budget, distance, temps_libre, niveau_energie, age, participation_max_semaine,
            regimes = [], allergies = [], modes_transport = [], langues = [],
            disponibilites = [], incompatibles = [], preferences = []
        } = req.body;

        const result = await client.query(
            `UPDATE Participant
             SET nom=$1, budget=$2, distance=$3, temps_libre=$4,
                 niveau_energie=$5, age=$6, participation_max_semaine=$7
             WHERE participant_id=$8
             RETURNING participant_id, nom, budget, distance, temps_libre AS "tempsLibere",
                       niveau_energie AS "niveauEnergie", age, participation_max_semaine AS "participationMaxSemaine",
                       updated_at AS "updatedAt", deleted_at AS "deletedAt", (deleted_at IS NOT NULL) AS "isDeleted"`,
            [nom, budget, distance, temps_libre, niveau_energie, age, participation_max_semaine, id]
        );

        if (result.rows.length === 0) return res.status(404).send("Participant non trouvé");

        // Supprime anciennes relations
        await client.query("DELETE FROM ParticipantPreferencesAlimentaires WHERE participant_id = $1", [id]);
        await client.query("DELETE FROM ParticipantAllergies WHERE participant_id = $1", [id]);
        await client.query("DELETE FROM ParticipantModesTransport WHERE participant_id = $1", [id]);
        await client.query("DELETE FROM ParticipantLangues WHERE participant_id = $1", [id]);
        await client.query("DELETE FROM ParticipantDisponibilites WHERE participant_id = $1", [id]);
        await client.query("DELETE FROM ParticipantIncompatibilites WHERE p1_id = $1", [id]);
        await client.query("DELETE FROM ParticipantPreferences WHERE participant_id = $1", [id]);

        // Réinsère les nouvelles relations
        for (const r of regimes)
            await client.query(`INSERT INTO ParticipantPreferencesAlimentaires VALUES ($1,$2)`, [id, r]);
        for (const a of allergies)
            await client.query(`INSERT INTO ParticipantAllergies VALUES ($1,$2)`, [id, a]);
        for (const m of modes_transport)
            await client.query(`INSERT INTO ParticipantModesTransport VALUES ($1,$2)`, [id, m]);
        for (const l of langues)
            await client.query(`INSERT INTO ParticipantLangues VALUES ($1,$2)`, [id, l]);
        for (const d of disponibilites)
            await client.query(`INSERT INTO ParticipantDisponibilites VALUES ($1,$2)`, [id, d]);
        for (const i of incompatibles)
            if (i !== parseInt(id))
                await client.query(`INSERT INTO ParticipantIncompatibilites VALUES ($1,$2)`, [id, i]);
        for (const pref of preferences)
            await client.query(`INSERT INTO ParticipantPreferences VALUES ($1,$2)`, [id, pref]);

        await client.query("COMMIT");
        res.json({ message: "Participant mis à jour", participant: result.rows[0] });
    } catch (err) {
        await client.query("ROLLBACK");
        console.error("Erreur lors de la mise à jour du participant :", err.message);
        res.status(500).send("Erreur interne du serveur");
    } finally {
        client.release();
    }
};

/**
 * Supprime un participant (soft delete)
 */
const deleteParticipant = async (req, res) => {
    const { id } = req.params;
    try {
        const result = await pool.query(
            `UPDATE Participant
             SET deleted_at = NOW()
             WHERE participant_id = $1
             RETURNING participant_id, nom, updated_at AS "updatedAt",
                       deleted_at AS "deletedAt", true AS "isDeleted"`,
            [id]
        );
        if (result.rows.length === 0) return res.status(404).send("Participant non trouvé");
        res.json({ message: "Participant supprimé", data: result.rows[0] });
    } catch (err) {
        console.error("Erreur lors de la suppression du participant :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

module.exports = {
    getParticipantsChanges,
    getAllParticipants,
    getParticipantById,
    createParticipant,
    updateParticipant,
    deleteParticipant
};