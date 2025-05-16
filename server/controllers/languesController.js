/**
 * @file languesController.js
 * @brief Contrôleur pour la gestion des langues dans la base de données
 */

const pool = require("../config/db");

/**
 * Récupère et retourne toutes les langues enregistrées dans la base de données
 */
const getAllLangues = async (req, res) => {
    try {
        const result = await pool.query("SELECT langue_id, nom, updated_at AS \"updatedAt\" FROM Langue WHERE deleted_at IS NULL");
        res.json(result.rows);
    } catch (err) {
        console.error("Erreur lors de la récupération des langues :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Récupère et retourne une langue précise en fonction de son identifiant
 */
const getLangueById = async (req, res) => {
    const { id } = req.params;
    try {
        const result = await pool.query("SELECT langue_id, nom, updated_at AS \"updatedAt\" FROM Langue WHERE langue_id = $1 AND deleted_at IS NULL", [id]);
        if (result.rows.length === 0) return res.status(404).send("Langue non trouvée");
        res.json(result.rows[0]);
    } catch (err) {
        console.error("Erreur lors de la récupération de la langue :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Crée une nouvelle langue et renvoie la ligne créée.
 */
const createLangue = async (req, res) => {
    const { nom } = req.body;
    try {
        const result = await pool.query(
            `INSERT INTO Langue (nom) VALUES ($1) 
                RETURNING langue_id, nom, updated_at AS "updatedAt", deleted_at AS "deletedAt", false AS "isDeleted"`,
            [nom]
        );
        res.status(201).json(result.rows[0]);
    } catch (err) {
        console.error("Erreur création langue :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Met à jour une langue existante et renvoie la ligne mise à jour.
 */
const updateLangue = async (req, res) => {
    const { id } = req.params;
    const { nom } = req.body;
    try {
        const result = await pool.query(
            `UPDATE Langue 
                SET nom = $1 
                WHERE langue_id = $2 
                RETURNING langue_id, nom, updated_at AS "updatedAt", deleted_at AS "deletedAt", (deleted_at IS NOT NULL) AS "isDeleted"`,
            [nom, id]
        );
        if (result.rows.length === 0) return res.status(404).send("Langue non trouvée");
        res.json(result.rows[0]);
    } catch (err) {
        console.error("Erreur mise à jour langue :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Supprime une langue en fonction de son identifiant et renvoie la ligne supprimée
 */
const deleteLangue = async (req, res) => {
    const { id } = req.params;
    try {
        const result = await pool.query(
            `UPDATE Langue 
                SET deleted_at = NOW() 
                WHERE langue_id = $1 
                RETURNING langue_id, nom, updated_at AS "updatedAt", deleted_at AS "deletedAt", true AS "isDeleted"`,
            [id]
        );
        if (result.rows.length === 0) return res.status(404).send("Langue non trouvée");
        res.json({ message: "Langue supprimée", data: result.rows[0] });
    } catch (err) {
        console.error("Erreur suppression langue :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

module.exports = {
    getAllLangues,
    getLangueById,
    createLangue,
    updateLangue,
    deleteLangue
};
