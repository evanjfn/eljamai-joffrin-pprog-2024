/**
 * @file participants.js
 * @brief Définition des routes pour les langues parlées
 */

const express = require('express');
const router = express.Router();
const languesController = require('../controllers/languesController');

// Pour obtenir toutes les langues parlées
router.get("/", languesController.getAllLangues);

// Pour une langue précise par son ID
router.get("/:id", languesController.getLangueById);

// Pour créer une nouvelle langue
router.post("/", languesController.createLangue);

// Pour mettre à jour une langue existante par son ID
router.put("/:id", languesController.updateLangue);

// Pour supprimer une langue par son ID
router.delete("/:id", languesController.deleteLangue);

module.exports = router;