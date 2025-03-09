# ActivIdeas - Partie serveur

Cette API NodeJS côté serveur gère des appels à l'API, effectue des requêtes vers la base de données PostgreSQL et renvoie des données au format JSON. L'API utilise les dépendances suivantes :

- **Express** pour créer le serveur et définir les routes.
- **dotenv** pour charger les variables d'environnement.
- **pg** pour interagir avec la base de données PostgreSQL.

---

## Prérequis

Avant de commencer, assurez-vous d'avoir **Node.js** et **npm** installés sur votre machine.

Pour vérifier, lancez dans votre terminal :

```bash
node -v
npm -v
```

Si ce n'est pas le cas, téléchargez-les et installez-les depuis [nodejs.org](https://nodejs.org/).

---

## Installation des dépendances

Dans le répertoire du projet, exécutez la commande suivante pour installer les dépendances nécessaires :

```bash
npm install express dotenv pg
```

---

## Configuration des variables d'environnement

Créez un fichier nommé **.env** à la racine du dossier **server**. Ce fichier doit contenir vos variables sensibles de configuration. **Attention à ne JAMAIS push ce fichier sur Git**.

Voici un exemple de `.env` :

```env
DB_HOST=localhost           # Adresse de l'hôte de la BDD
DB_PORT=5432                # Port de la BDD
DB_NAME=activideas          # Nom de la base
DB_USER=mon_utilisateur     # Nom d'utilisateur de la BDD
DB_PASS=mon_mot_de_passe    # Mot de passe de la BDD
SERVER_PORT=3000            # Port d'écoute du serveur
```

---

## Lancer le serveur

Pour démarrer le serveur, utilisez la commande suivante :

```bash
npm start
```

Le serveur se lancera sur le port défini par la variable `SERVER_PORT` dans le fichier `.env`.

---

## Structure de la partie serveur

La structure de la partie est la suivante :

```
server/
├── config/
    └── consts.js                   // Définition des constantes (reprises pour certaines des variables d'environnement)
│   └── db.js                       // Configuration de la connexion à PostgreSQL
├── controllers/
│   ├── activitiesController.js     // Logique de l'API pour les activités
│   └── participantsController.js   // Logique de l'API pour les participants
├── routes/
│   ├── activities.js               // Routes pour les activités
│   └── participants.js             // Routes pour les participants
├── server.js                       // Fichier principal pour démarrer le serveur
├── .env                            // Fichier de configuration des variables d'environnement
└── package.json
```