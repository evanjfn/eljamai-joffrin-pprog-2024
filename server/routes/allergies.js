/**
 * @file allergies.js
 * @brief Définition des routes pour les allergies
 */

const express = require('express');
const router = express.Router();
const allergiesController = require('../controllers/allergiesController');

// Pour obtenir toutes les allergies
router.get("/", allergiesController.getAllAllergies);

// Pour obtenir une allergie précise par son ID
router.get("/:id", allergiesController.getAllergyById);

// Pour créer une nouvelle allergie
router.post("/", allergiesController.createAllergy);

// Pour mettre à jour une allergie existante par son ID
router.put("/:id", allergiesController.updateAllergy);

// Pour supprimer une allergie par son ID
router.delete("/:id", allergiesController.deleteAllergy);

module.exports = router;