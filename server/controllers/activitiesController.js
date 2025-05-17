/**
 * @file activitiesController.js
 * @brief Contrôleur pour la gestion des activités et leurs relations
 */

const pool = require("../config/db");

/**
 * Récupère et retourne toutes les activités actives
 */
const getAllActivities = async (req, res) => {
    try {
        const result = await pool.query(
            `SELECT
                a.activite_id,
                a.nom,
                a.prix,
                a.priorite,
                a.duree,
                a.intensite,
                a.lieu,
                a.energie_min,
                a.distance_moyenne,
                a.participation_max_pers,
                a.age_min,
                COALESCE(json_agg(DISTINCT al.langue_id) FILTER (WHERE al.langue_id IS NOT NULL), '[]') AS langues,
                COALESCE(json_agg(DISTINCT rg.regime_id) FILTER (WHERE rg.regime_id IS NOT NULL), '[]') AS regimes,
                COALESCE(json_agg(DISTINCT ay.allergie_id) FILTER (WHERE ay.allergie_id IS NOT NULL), '[]') AS allergies,
                COALESCE(json_agg(DISTINCT mt.mode_transport_id)
                      FILTER (WHERE mt.mode_transport_id IS NOT NULL), '[]') AS modes_transport,
                COALESCE(json_agg(DISTINCT cr.jour) FILTER (WHERE cr.jour IS NOT NULL), '[]') AS creneaux,
                a.updated_at AS "updatedAt"
            FROM Activite a
            LEFT JOIN ActiviteLangues al ON a.activite_id = al.activite_id
            LEFT JOIN ActiviteRegimes rg ON a.activite_id = rg.activite_id
            LEFT JOIN ActiviteAllergies ay ON a.activite_id = ay.activite_id
            LEFT JOIN ActiviteModesTransport mt ON a.activite_id = mt.activite_id
            LEFT JOIN ActiviteCreneaux cr ON a.activite_id = cr.activite_id
            WHERE a.deleted_at IS NULL
            GROUP BY a.activite_id`
        );
        res.json(result.rows);
    } catch (err) {
        console.error("Erreur lors de la récupération des activités :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Récupère une activité précise par son ID (si non supprimée)
 */
const getActivityById = async (req, res) => {
    const { id } = req.params;
    try {
        const result = await pool.query(
            `SELECT
                a.activite_id,
                a.nom,
                a.prix,
                a.priorite,
                a.duree,
                a.intensite,
                a.lieu,
                a.energie_min,
                a.distance_moyenne,
                a.participation_max_pers,
                a.age_min,
                COALESCE(json_agg(DISTINCT al.langue_id) FILTER (WHERE al.langue_id IS NOT NULL), '[]') AS langues,
                COALESCE(json_agg(DISTINCT rg.regime_id) FILTER (WHERE rg.regime_id IS NOT NULL), '[]') AS regimes,
                COALESCE(json_agg(DISTINCT ay.allergie_id) FILTER (WHERE ay.allergie_id IS NOT NULL), '[]') AS allergies,
                COALESCE(json_agg(DISTINCT mt.mode_transport_id)
                      FILTER (WHERE mt.mode_transport_id IS NOT NULL), '[]') AS modes_transport,
                COALESCE(json_agg(DISTINCT cr.jour) FILTER (WHERE cr.jour IS NOT NULL), '[]') AS creneaux,
                a.updated_at AS "updatedAt"
            FROM Activite a
            LEFT JOIN ActiviteLangues al ON a.activite_id = al.activite_id
            LEFT JOIN ActiviteRegimes rg ON a.activite_id = rg.activite_id
            LEFT JOIN ActiviteAllergies ay ON a.activite_id = ay.activite_id
            LEFT JOIN ActiviteModesTransport mt ON a.activite_id = mt.activite_id
            LEFT JOIN ActiviteCreneaux cr ON a.activite_id = cr.activite_id
            WHERE a.activite_id = $1 AND a.deleted_at IS NULL
            GROUP BY a.activite_id`,
            [id]
        );
        if (result.rows.length === 0) return res.status(404).send("Activité non trouvée");
        res.json(result.rows[0]);
    } catch (err) {
        console.error("Erreur lors de la récupération de l'activité :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Crée une activité et insère ses relations
 */
const createActivity = async (req, res) => {
    const client = await pool.connect();
    try {
        await client.query("BEGIN");
        const {
            nom, prix, priorite, duree, intensite, lieu, energie_min,
            distance_moyenne, participation_max_pers, age_min,
            langues = [], regimes = [], allergies = [], modes_transport = [], creneaux = []
        } = req.body;

        const insertMain = await client.query(
            `INSERT INTO Activite
         (nom, prix, priorite, duree, intensite, lieu, energie_min,
          distance_moyenne, participation_max_pers, age_min)
       VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9,$10)
       RETURNING activite_id, nom, prix, priorite, duree, intensite, lieu,
                 energie_min, distance_moyenne, participation_max_pers, age_min`,
            [nom, prix, priorite, duree, intensite, lieu, energie_min,
                distance_moyenne, participation_max_pers, age_min]
        );

        const activite = insertMain.rows[0];
        const aId = activite.activite_id;

        for (const l of langues)
            await client.query(
                `INSERT INTO ActiviteLangues (activite_id, langue_id)
         VALUES ($1, $2) ON CONFLICT DO NOTHING`,
                [aId, l]
            );
        for (const r of regimes)
            await client.query(
                `INSERT INTO ActiviteRegimes (activite_id, regime_id)
         VALUES ($1, $2) ON CONFLICT DO NOTHING`,
                [aId, r]
            );
        for (const a of allergies)
            await client.query(
                `INSERT INTO ActiviteAllergies (activite_id, allergie_id)
         VALUES ($1, $2) ON CONFLICT DO NOTHING`,
                [aId, a]
            );
        for (const m of modes_transport)
            await client.query(
                `INSERT INTO ActiviteModesTransport (activite_id, mode_transport_id)
         VALUES ($1, $2) ON CONFLICT DO NOTHING`,
                [aId, m]
            );
        for (const j of creneaux)
            await client.query(
                `INSERT INTO ActiviteCreneaux (activite_id, jour)
         VALUES ($1, $2) ON CONFLICT DO NOTHING`,
                [aId, j]
            );

        await client.query("COMMIT");
        res.status(201).json(activite);
    } catch (err) {
        await client.query("ROLLBACK");
        console.error("Erreur lors de la création de l'activité :", err.message);
        res.status(500).send("Erreur interne du serveur");
    } finally {
        client.release();
    }
};

/**
 * Met à jour une activité et ses relations
 */
const updateActivity = async (req, res) => {
    const client = await pool.connect();
    const { id } = req.params;
    try {
        await client.query("BEGIN");
        const {
            nom, prix, priorite, duree, intensite, lieu, energie_min,
            distance_moyenne, participation_max_pers, age_min,
            langues = [], regimes = [], allergies = [], modes_transport = [], creneaux = []
        } = req.body;

        const result = await client.query(
            `UPDATE Activite
       SET nom=$1, prix=$2, priorite=$3, duree=$4, intensite=$5, lieu=$6,
           energie_min=$7, distance_moyenne=$8, participation_max_pers=$9, age_min=$10
       WHERE activite_id=$11
       RETURNING activite_id, nom, prix, priorite, duree, intensite, lieu,
                 energie_min, distance_moyenne, participation_max_pers, age_min`,
            [nom, prix, priorite, duree, intensite, lieu, energie_min,
                distance_moyenne, participation_max_pers, age_min, id]
        );

        if (result.rows.length === 0) return res.status(404).send("Activité non trouvée");

        // Supprime anciennes relations
        for (const table of [
            "ActiviteLangues", "ActiviteRegimes",
            "ActiviteAllergies", "ActiviteModesTransport",
            "ActiviteCreneaux"
        ]) {
            await client.query(`DELETE FROM ${table} WHERE activite_id = $1`, [id]);
        }

        // Réinsère les nouvelles
        for (const l of langues)
            await client.query(`INSERT INTO ActiviteLangues VALUES ($1,$2)`, [id, l]);
        for (const r of regimes)
            await client.query(`INSERT INTO ActiviteRegimes VALUES ($1,$2)`, [id, r]);
        for (const a of allergies)
            await client.query(`INSERT INTO ActiviteAllergies VALUES ($1,$2)`, [id, a]);
        for (const m of modes_transport)
            await client.query(`INSERT INTO ActiviteModesTransport VALUES ($1,$2)`, [id, m]);
        for (const j of creneaux)
            await client.query(`INSERT INTO ActiviteCreneaux VALUES ($1,$2)`, [id, j]);

        await client.query("COMMIT");
        res.json({ message: "Activité mise à jour", activite: result.rows[0] });
    } catch (err) {
        await client.query("ROLLBACK");
        console.error("Erreur lors de la mise à jour de l'activité :", err.message);
        res.status(500).send("Erreur interne du serveur");
    } finally {
        client.release();
    }
};

/**
 * Supprime une activité (soft delete)
 */
const deleteActivity = async (req, res) => {
    const { id } = req.params;
    try {
        const result = await pool.query(
            `UPDATE Activite
       SET deleted_at = NOW()
       WHERE activite_id = $1
       RETURNING activite_id, nom`,
            [id]
        );
        if (result.rows.length === 0) return res.status(404).send("Activité non trouvée");
        res.json({ message: "Activité supprimée", data: result.rows[0] });
    } catch (err) {
        console.error("Erreur lors de la suppression de l'activité :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

module.exports = {
    getAllActivities,
    getActivityById,
    createActivity,
    updateActivity,
    deleteActivity
};