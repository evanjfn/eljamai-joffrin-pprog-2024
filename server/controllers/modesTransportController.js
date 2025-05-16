/**
 * @file modesTransportController.js
 * @brief Contrôleur pour la gestion des modes de transport dans la base de données
 */

const pool = require("../config/db");

/**
 * Récupère et retourne tous les modes de transport enregistrés dans la base de données
 */
const getAllModesTransport = async (req, res) => {
    try {
        const result = await pool.query(
            `SELECT mode_transport_id, nom, updated_at AS "updatedAt"
             FROM ModeTransport
             WHERE deleted_at IS NULL`
        );
        res.json(result.rows);
    } catch (err) {
        console.error("Erreur lors de la récupération des modes de transport :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Récupère et retourne un mode de transport précis en fonction de son identifiant
 */
const getModeTransportById = async (req, res) => {
    const { id } = req.params;
    try {
        const result = await pool.query(
            `SELECT mode_transport_id, nom, updated_at AS "updatedAt"
             FROM ModeTransport
             WHERE mode_transport_id = $1
               AND deleted_at IS NULL`,
            [id]
        );
        if (result.rows.length === 0) return res.status(404).send("Mode de transport non trouvé");
        res.json(result.rows[0]);
    } catch (err) {
        console.error("Erreur lors de la récupération du mode de transport :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Crée un nouveau mode de transport et renvoie la ligne créée.
 */
const createModeTransport = async (req, res) => {
    const { nom } = req.body;
    try {
        const result = await pool.query(
            `INSERT INTO ModeTransport (nom)
             VALUES ($1)
             RETURNING mode_transport_id, nom, updated_at AS "updatedAt", deleted_at AS "deletedAt", false AS "isDeleted"`,
            [nom]
        );
        res.status(201).json(result.rows[0]);
    } catch (err) {
        console.error("Erreur lors de la création du mode de transport :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Met à jour un mode de transport existant et renvoie la ligne mise à jour.
 */
const updateModeTransport = async (req, res) => {
    const { id } = req.params;
    const { nom } = req.body;
    try {
        const result = await pool.query(
            `UPDATE ModeTransport
             SET nom = $1
             WHERE mode_transport_id = $2
             RETURNING mode_transport_id, nom, updated_at AS "updatedAt", deleted_at AS "deletedAt", (deleted_at IS NOT NULL) AS "isDeleted"`,
            [nom, id]
        );
        if (result.rows.length === 0) return res.status(404).send("Mode de transport non trouvé");
        res.json(result.rows[0]);
    } catch (err) {
        console.error("Erreur lors de la mise à jour du mode de transport :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Supprime un mode de transport en fonction de son identifiant et renvoie la ligne supprimée
 */
const deleteModeTransport = async (req, res) => {
    const { id } = req.params;
    try {
        const result = await pool.query(
            `UPDATE ModeTransport
             SET deleted_at = NOW()
             WHERE mode_transport_id = $1
             RETURNING mode_transport_id, nom, updated_at AS "updatedAt", deleted_at AS "deletedAt", true AS "isDeleted"`,
            [id]
        );
        if (result.rows.length === 0) return res.status(404).send("Mode de transport non trouvé");
        res.json({ message: "Mode de transport supprimé", data: result.rows[0] });
    } catch (err) {
        console.error("Erreur lors de la suppression du mode de transport :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

module.exports = {
    getAllModesTransport,
    getModeTransportById,
    createModeTransport,
    updateModeTransport,
    deleteModeTransport
};