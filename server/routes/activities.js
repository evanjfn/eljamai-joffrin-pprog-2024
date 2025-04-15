/**
 * @file activities.js
 * @brief Définition des routes pour les activités
 */

const express = require('express');
const router = express.Router();
const activitiesController = require('../controllers/activitiesController');

// Pour obtenir toutes les activités
router.get("/", activitiesController.getAllActivities);

// Pour une activité précise par son ID
router.get("/:id", activitiesController.getActivityById);

// Pour créer une nouvelle activité
router.post("/", activitiesController.createActivity);

// Pour mettre à jour une activité existante par son ID
router.put("/:id", activitiesController.updateActivity);

// Pour supprimer une activité par son ID
router.delete("/:id", activitiesController.deleteActivity);

module.exports = router;