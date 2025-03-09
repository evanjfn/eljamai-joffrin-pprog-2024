/**
 * @file db.js
 * @brief Configuration de la connexion à la base de données PostgreSQL
 */

const { Pool } = require('pg');
const { dbConfig } = require('./consts');

/**
 * Pool de connexion à la BDD
 */
const pool = new Pool({
    user: dbConfig.user,
    host: dbConfig.host,
    database: dbConfig.database,
    password: dbConfig.password,
    port: dbConfig
});

module.exports = {
    pool
};