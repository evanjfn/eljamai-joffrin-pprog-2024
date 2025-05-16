/**
 * @file consts.js
 * @brief Configuration des constantes de l'application (base de données, etc.)
 */

require('dotenv').config();

/**
 * Configuration de la base de données
 */
const dbConfig = {
    host: process.env.DB_HOST,          // L'adresse du serveur de base de données
    port: process.env.DB_PORT,          // Le port du serveur de base de données
    database: process.env.DB_NAME,      // Le nom de la base de données
    user: process.env.DB_USER,          // Le nom d'utilisateur de la base de données
    password: process.env.DB_PASSWORD   // Le mot de passe de la base de données
};

/** Port du serveur HTTP */
const serverPort = process.env.SERVER_PORT;

module.exports = {
    serverPort,
    dbConfig
};