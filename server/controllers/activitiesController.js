/**
 * @file activitiesController.js
 * @brief Contrôleur pour la gestion des activités et leurs relations
 */

const pool = require("../db");

/**
 * Récupère toutes les activités
 */
const getAllActivities = async (req, res) => {
    try {
        const result = await pool.query("SELECT * FROM Activite");
        res.json(result.rows);
    } catch (err) {
        console.error("Erreur lors de la récupération des activités :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Récupère une activité précise par son ID
 */
const getActivityById = async (req, res) => {
    const { id } = req.params;
    try {
        const result = await pool.query("SELECT * FROM Activite WHERE activite_id = $1", [id]);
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
            `INSERT INTO Activite (nom, prix, priorite, duree, intensite, lieu, energie_min, distance_moyenne, participation_max_pers, age_min)
       VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9,$10) RETURNING activite_id`,
            [nom, prix, priorite, duree, intensite, lieu, energie_min, distance_moyenne, participation_max_pers, age_min]
        );

        const activite_id = insertMain.rows[0].activite_id;

        for (const langue_id of langues)
            await client.query(`INSERT INTO ActiviteLangues VALUES ($1, $2) ON CONFLICT DO NOTHING`, [activite_id, langue_id]);

        for (const regime_id of regimes)
            await client.query(`INSERT INTO ActiviteRegimes VALUES ($1, $2) ON CONFLICT DO NOTHING`, [activite_id, regime_id]);

        for (const allergie_id of allergies)
            await client.query(`INSERT INTO ActiviteAllergies VALUES ($1, $2) ON CONFLICT DO NOTHING`, [activite_id, allergie_id]);

        for (const mode_id of modes_transport)
            await client.query(`INSERT INTO ActiviteModesTransport VALUES ($1, $2) ON CONFLICT DO NOTHING`, [activite_id, mode_id]);

        for (const jour of creneaux)
            await client.query(`INSERT INTO ActiviteCreneaux VALUES ($1, $2) ON CONFLICT DO NOTHING`, [activite_id, jour]);

        await client.query("COMMIT");
        res.status(201).json({ message: "Activité créée", activite_id });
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
            `UPDATE Activite SET nom=$1, prix=$2, priorite=$3, duree=$4, intensite=$5, lieu=$6, energie_min=$7,
       distance_moyenne=$8, participation_max_pers=$9, age_min=$10
       WHERE activite_id=$11 RETURNING *`,
            [nom, prix, priorite, duree, intensite, lieu, energie_min, distance_moyenne, participation_max_pers, age_min, id]
        );

        if (result.rows.length === 0) return res.status(404).send("Activité non trouvée");

        // On supprime les anciennes relations
        const tables = [
            "ActiviteLangues",
            "ActiviteRegimes",
            "ActiviteAllergies",
            "ActiviteModesTransport",
            "ActiviteCreneaux"
        ];
        for (const table of tables)
            await client.query(`DELETE FROM ${table} WHERE activite_id = $1`, [id]);

        // On (ré)insère les nouvelles
        for (const langue_id of langues)
            await client.query(`INSERT INTO ActiviteLangues VALUES ($1, $2)`, [id, langue_id]);

        for (const regime_id of regimes)
            await client.query(`INSERT INTO ActiviteRegimes VALUES ($1, $2)`, [id, regime_id]);

        for (const allergie_id of allergies)
            await client.query(`INSERT INTO ActiviteAllergies VALUES ($1, $2)`, [id, allergie_id]);

        for (const mode_id of modes_transport)
            await client.query(`INSERT INTO ActiviteModesTransport VALUES ($1, $2)`, [id, mode_id]);

        for (const jour of creneaux)
            await client.query(`INSERT INTO ActiviteCreneaux VALUES ($1, $2)`, [id, jour]);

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
 * Supprime une activité
 */
const deleteActivity = async (req, res) => {
    const { id } = req.params;
    try {
        const result = await pool.query(
            "DELETE FROM Activite WHERE activite_id = $1 RETURNING *",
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
