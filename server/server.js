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
const allergiesRoutes = require('./routes/allergies');
const languesRoutes = require('./routes/langues');
const modesTransportRoutes = require('./routes/modesTransport');
const regimesRoutes = require('./routes/regimes');

app.use('/api/v1/activities', activitiesRoutes);
app.use('/api/v1/participants', participantsRoutes);
app.use('/api/v1/allergies', allergiesRoutes);
app.use('/api/v1/langues', languesRoutes);
app.use('/api/v1/modesTransport', modesTransportRoutes);
app.use('/api/v1/regimes', regimesRoutes);

// Démarrage du serveur
app.listen(serverPort, '0.0.0.0', () => {
    console.log(`Serveur démarré sur http://localhost:${serverPort}`);
});