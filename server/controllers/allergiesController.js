/**
 * @file allergiesController.js
 * @brief Contrôleur pour la gestion des allergies dans la base de données
 */

const pool = require("../config/db");

/**
 * Récupère et retourne toutes les allergies enregistrées dans la base de données
 */
const getAllAllergies = async (req, res) => {
    try {
        const result = await pool.query(
            `SELECT allergie_id, nom, updated_at AS "updatedAt"
             FROM Allergie
             WHERE deleted_at IS NULL`
        );
        res.json(result.rows);
    } catch (err) {
        console.error("Erreur lors de la récupération des allergies :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Récupère et retourne une allergie précise en fonction de son identifiant
 */
const getAllergyById = async (req, res) => {
    const { id } = req.params;
    try {
        const result = await pool.query(
            `SELECT allergie_id, nom, updated_at AS "updatedAt"
             FROM Allergie
             WHERE allergie_id = $1
               AND deleted_at IS NULL`,
            [id]
        );
        if (result.rows.length === 0) return res.status(404).send("Allergie non trouvée");
        res.json(result.rows[0]);
    } catch (err) {
        console.error("Erreur lors de la récupération de l'allergie :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Crée une nouvelle allergie et renvoie la ligne créée.
 */
const createAllergy = async (req, res) => {
    const { nom } = req.body;
    try {
        const result = await pool.query(
            `INSERT INTO Allergie (nom)
             VALUES ($1)
             RETURNING allergie_id, nom, updated_at AS "updatedAt", deleted_at AS "deletedAt", false AS "isDeleted"`,
            [nom]
        );
        res.status(201).json(result.rows[0]);
    } catch (err) {
        console.error("Erreur lors de la création de l'allergie :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Met à jour une allergie existante et renvoie la ligne mise à jour.
 */
const updateAllergy = async (req, res) => {
    const { id } = req.params;
    const { nom } = req.body;
    try {
        const result = await pool.query(
            `UPDATE Allergie
             SET nom = $1
             WHERE allergie_id = $2
             RETURNING allergie_id, nom, updated_at AS "updatedAt", deleted_at AS "deletedAt", (deleted_at IS NOT NULL) AS "isDeleted"`,
            [nom, id]
        );
        if (result.rows.length === 0) return res.status(404).send("Allergie non trouvée");
        res.json(result.rows[0]);
    } catch (err) {
        console.error("Erreur lors de la mise à jour de l'allergie :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Supprime une allergie en fonction de son identifiant et renvoie la ligne supprimée
 */
const deleteAllergy = async (req, res) => {
    const { id } = req.params;
    try {
        const result = await pool.query(
            `UPDATE Allergie
             SET deleted_at = NOW()
             WHERE allergie_id = $1
             RETURNING allergie_id, nom, updated_at AS "updatedAt", deleted_at AS "deletedAt", true AS "isDeleted"`,
            [id]
        );
        if (result.rows.length === 0) return res.status(404).send("Allergie non trouvée");
        res.json({ message: "Allergie supprimée", data: result.rows[0] });
    } catch (err) {
        console.error("Erreur lors de la suppression de l'allergie :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

module.exports = {
    getAllAllergies,
    getAllergyById,
    createAllergy,
    updateAllergy,
    deleteAllergy
};