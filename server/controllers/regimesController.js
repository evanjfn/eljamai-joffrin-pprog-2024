/**
 * @file regimesController.js
 * @brief Contrôleur pour la gestion des régimes alimentaires dans la base de données
 */

const pool = require("../db");

/**
 * Récupère et retourne tous les régimes alimentaires enregistrés dans la base de données
 */
const getAllRegimes = async (req, res) => {
    try {
        const result = await pool.query("SELECT * FROM Regime");
        res.json(result.rows);
    } catch (err) {
        console.error("Erreur lors de la récupération des régimes alimentaires :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Récupère et retourne un régime alimentaire précis en fonction de son identifiant
 */
const getRegimeById = async (req, res) => {
    const { id } = req.params;
    try {
        const result = await pool.query("SELECT * FROM Regime WHERE regime_id = $1", [id]);
        if (result.rows.length === 0) return res.status(404).send("Régime alimentaire non trouvé");
        res.json(result.rows[0]);
    } catch (err) {
        console.error("Erreur lors de la récupération du régime alimentaire :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Crée un nouveau régime alimentaire et renvoie la ligne créée.
 */
const createRegime = async (req, res) => {
    const { nom } = req.body;
    try {
        const result = await pool.query(
            "INSERT INTO Regime (nom) VALUES ($1) RETURNING *",
            [nom]
        );
        res.status(201).json(result.rows[0]);
    } catch (err) {
        console.error("Erreur lors de la création du régime alimentaire :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Met à jour un régime alimentaire existant et renvoie la ligne mise à jour.
 */
const updateRegime = async (req, res) => {
    const { id } = req.params;
    const { nom } = req.body;
    try {
        const result = await pool.query(
            "UPDATE Regime SET nom = $1 WHERE regime_id = $2 RETURNING *",
            [nom, id]
        );
        if (result.rows.length === 0) return res.status(404).send("Régime alimentaire non trouvé");
        res.json(result.rows[0]);
    } catch (err) {
        console.error("Erreur lors de la mise à jour du régime alimentaire :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

/**
 * Supprime un régime alimentaire en fonction de son identifiant et renvoie la ligne supprimée
 */
const deleteRegime = async (req, res) => {
    const { id } = req.params;
    try {
        const result = await pool.query(
            "DELETE FROM Regime WHERE regime_id = $1 RETURNING *",
            [id]
        );
        if (result.rows.length === 0) return res.status(404).send("Régime alimentaire non trouvé");
        res.json({ message: "Régime alimentaire supprimé", data: result.rows[0] });
    } catch (err) {
        console.error("Erreur lors de la suppression du régime alimentaire :", err.message);
        res.status(500).send("Erreur interne du serveur");
    }
};

module.exports = {
    getAllRegimes,
    getRegimeById,
    createRegime,
    updateRegime,
    deleteRegime
};
