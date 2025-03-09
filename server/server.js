/**
 * @file server.js
 * @brief Point d'entrée principal de l'application serveur
 */

const express = require('express');
const { serverPort } = require('./config/consts');
const app = express();

// Middleware pour parser les requêtes en JSON
app.use(express.json());

// Les routes de l'API
const activitiesRoutes = require('./routes/activities');
const participantsRoutes = require('./routes/participants');

app.use('/api/v1/activities', activitiesRoutes);
app.use('/api/v1/participants', participantsRoutes);

// Démarrage du serveur
app.listen(serverPort, () => {
    console.log(`Serveur démarré sur http://localhost:${serverPort}`);
});