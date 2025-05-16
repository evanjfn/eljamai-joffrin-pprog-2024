/**
 * @file modesTransport.js
 * @brief Définition des routes pour les modes de transport
 */

const express = require('express');
const router = express.Router();
const modesTransportController = require('../controllers/modesTransportController');

// Pour obtenir tous les modes de transport
router.get("/", modesTransportController.getAllModesTransport);

// Pour obtenir un mode de transport précis par son ID
router.get("/:id", modesTransportController.getModeTransportById);

// Pour créer un nouveau mode de transport
router.post("/", modesTransportController.createModeTransport);

// Pour mettre à jour un mode de transport existant par son ID
router.put("/:id", modesTransportController.updateModeTransport);

// Pour supprimer un mode de transport par son ID
router.delete("/:id", modesTransportController.deleteModeTransport);

module.exports = router;