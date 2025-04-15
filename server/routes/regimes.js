/**
 * @file regimes.js
 * @brief Définition des routes pour les régimes
 */

const express = require('express');
const router = express.Router();
const regimesController = require('../controllers/regimesController');

// Pour obtenir tous les régimes
router.get("/", regimesController.getAllRegimes);

// Pour obtenir un régime précis par son ID
router.get("/:id", regimesController.getRegimeById);

// Pour créer un nouveau régime
router.post("/", regimesController.createRegime);

// Pour mettre à jour un régime existant par son ID
router.put("/:id", regimesController.updateRegime);

// Pour supprimer un régime par son ID
router.delete("/:id", regimesController.deleteRegime);

module.exports = router;