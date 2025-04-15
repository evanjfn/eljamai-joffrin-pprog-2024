/**
 * @file participants.js
 * @brief Définition des routes pour les participants
 */

const express = require('express');
const router = express.Router();
const participantsController = require('../controllers/participantsController');

// Pour obtenir tous les participants
router.get("/", participantsController.getAllParticipants);

// Pour un participant précis par son ID
router.get("/:id", participantsController.getParticipantById);

// Pour créer un nouveau participant
router.post("/", participantsController.createParticipant);

// Pour mettre à jour un participant existant par son ID
router.put("/:id", participantsController.updateParticipant);

// Pour supprimer un participant par son ID
router.delete("/:id", participantsController.deleteParticipant);

module.exports = router;