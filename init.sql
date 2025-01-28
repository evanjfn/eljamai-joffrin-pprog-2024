-- Suppression des tables et types existants pour repartir sur un schéma vierge.
DROP TABLE IF EXISTS participants_disponibilites CASCADE;
DROP TABLE IF EXISTS participants_incompatibilites CASCADE;
DROP TABLE IF EXISTS participants_preferences CASCADE;
DROP TABLE IF EXISTS participants_allergies CASCADE;
DROP TABLE IF EXISTS participants_regimes CASCADE;
DROP TABLE IF EXISTS participants_modes_transport CASCADE;
DROP TABLE IF EXISTS participants_langues CASCADE;
DROP TABLE IF EXISTS participants_activites_passees CASCADE;

DROP TABLE IF EXISTS activites_creneaux CASCADE;
DROP TABLE IF EXISTS activites_allergies CASCADE;
DROP TABLE IF EXISTS activites_regimes CASCADE;
DROP TABLE IF EXISTS activites_modes_transport CASCADE;
DROP TABLE IF EXISTS activites_langues CASCADE;

DROP TABLE IF EXISTS participants CASCADE;
DROP TABLE IF EXISTS activites CASCADE;

DROP TYPE IF EXISTS jour_semaine CASCADE;
DROP TYPE IF EXISTS intensite_activite CASCADE;
DROP TYPE IF EXISTS niveau_energie CASCADE;
DROP TYPE IF EXISTS lieu_activite CASCADE;


-------------------------------------------------------------------------------
-- Création des types ENUM pour les champs spécifiques.
CREATE TYPE jour_semaine AS ENUM (
    'lundi','mardi','mercredi','jeudi','vendredi','samedi','dimanche'
);

CREATE TYPE intensite_activite AS ENUM (
    'calme','moyen','actif','dynamique'
);

CREATE TYPE niveau_energie AS ENUM (
    'faible','moyen','eleve'
);

CREATE TYPE lieu_activite AS ENUM (
    'interieur','exterieur'
);


-------------------------------------------------------------------------------
-- Table "participants"
-- Stocke les informations principales d'un participant.
CREATE TABLE participants (
    participant_id         SERIAL        PRIMARY KEY,
    nom                    TEXT          NOT NULL UNIQUE,
    budget                 INT           NOT NULL CHECK (budget >= 0),
    distance               INT           NOT NULL CHECK (distance >= 0),
    temps_libre            INT           NOT NULL CHECK (temps_libre >= 0),
    niveau_energie         niveau_energie NOT NULL,
    age                    INT           NOT NULL CHECK (age >= 0),
    participation_max_semaine INT        NOT NULL CHECK (participation_max_semaine >= 0)
);


-------------------------------------------------------------------------------
-- Table de liaison "participants_disponibilites"
-- Stocke les jours de la semaine où le participant est disponible.
CREATE TABLE participants_disponibilites (
    participant_id   INT           NOT NULL,
    jour             jour_semaine  NOT NULL,
    PRIMARY KEY (participant_id, jour),
    FOREIGN KEY (participant_id) REFERENCES participants(participant_id) 
        ON DELETE CASCADE
);


-------------------------------------------------------------------------------
-- Table de liaison "participants_incompatibilites"
-- Stocke les participants incompatibles (p1 ne peut pas faire d'activité avec p2).
CREATE TABLE participants_incompatibilites (
    p1_id  INT NOT NULL,
    p2_id  INT NOT NULL,
    PRIMARY KEY (p1_id, p2_id),
    FOREIGN KEY (p1_id) REFERENCES participants(participant_id) ON DELETE CASCADE,
    FOREIGN KEY (p2_id) REFERENCES participants(participant_id) ON DELETE CASCADE,
    CHECK (p1_id <> p2_id)
);


-------------------------------------------------------------------------------
-- Table de liaison "participants_preferences"
-- Stocke les activités préférées par chaque participant.
CREATE TABLE participants_preferences (
    participant_id  INT  NOT NULL,
    activite_id     INT  NOT NULL,
    PRIMARY KEY (participant_id, activite_id),
    FOREIGN KEY (participant_id) REFERENCES participants(participant_id) ON DELETE CASCADE,
    FOREIGN KEY (activite_id)    REFERENCES activites(activite_id)      ON DELETE CASCADE
);


-------------------------------------------------------------------------------
-- Table de liaison "participants_allergies"
-- Stocke la liste des allergies du participant (gluten, lactose...)
CREATE TABLE participants_allergies (
    participant_id  INT   NOT NULL,
    allergie        TEXT  NOT NULL,
    PRIMARY KEY (participant_id, allergie),
    FOREIGN KEY (participant_id) REFERENCES participants(participant_id) ON DELETE CASCADE
);


-------------------------------------------------------------------------------
-- Table de liaison "participants_regimes"
-- Stocke la liste des régimes alimentaires du participant (vegetarien, halal...)
CREATE TABLE participants_regimes (
    participant_id  INT   NOT NULL,
    regime          TEXT  NOT NULL,
    PRIMARY KEY (participant_id, regime),
    FOREIGN KEY (participant_id) REFERENCES participants(participant_id) ON DELETE CASCADE
);


-------------------------------------------------------------------------------
-- Table de liaison "participants_modes_transport"
-- Stocke les modes de transport utilisés par le participant (voiture, vélo...)
CREATE TABLE participants_modes_transport (
    participant_id  INT   NOT NULL,
    mode_transport  TEXT  NOT NULL,
    PRIMARY KEY (participant_id, mode_transport),
    FOREIGN KEY (participant_id) REFERENCES participants(participant_id) ON DELETE CASCADE
);


-------------------------------------------------------------------------------
-- Table de liaison "participants_langues"
-- Stocke les langues parlées par un participant (francais, anglais...)
CREATE TABLE participants_langues (
    participant_id  INT   NOT NULL,
    langue          TEXT  NOT NULL,
    PRIMARY KEY (participant_id, langue),
    FOREIGN KEY (participant_id) REFERENCES participants(participant_id) ON DELETE CASCADE
);


-------------------------------------------------------------------------------
-- Table de liaison "participants_activites_passees"
-- Stocke les activités déjà pratiquées par un participant (cette semaine)
-- pour éviter de proposer les mêmes activités.
CREATE TABLE participants_activites_passees (
    participant_id  INT   NOT NULL,
    activite_id     INT   NOT NULL,
    PRIMARY KEY (participant_id, activite_id),
    FOREIGN KEY (participant_id) REFERENCES participants(participant_id) ON DELETE CASCADE,
    FOREIGN KEY (activite_id)    REFERENCES activites(activite_id)      ON DELETE CASCADE
);


-------------------------------------------------------------------------------
-- Table "activites"
-- Stocke les informations principales sur les activités.
CREATE TABLE activites (
    activite_id        SERIAL          PRIMARY KEY,
    nom                TEXT            NOT NULL UNIQUE,
    prix               INT             NOT NULL CHECK (prix >= 0),
    priorite           INT             NOT NULL CHECK (priorite >= 0),
    duree              INT             NOT NULL CHECK (duree >= 0),
    intensite          intensite_activite NOT NULL,
    lieu               lieu_activite   NOT NULL,
    distance_moyenne   INT             NOT NULL CHECK (distance_moyenne >= 0),
    participation_max_pers INT         NOT NULL CHECK (participation_max_pers >= 0),
    age_min            INT             NOT NULL CHECK (age_min >= 0)
);


-------------------------------------------------------------------------------
-- Table de liaison "activites_creneaux"
-- Stocke les jours de la semaine où l'activité est possible.
CREATE TABLE activites_creneaux (
    activite_id    INT          NOT NULL,
    jour           jour_semaine NOT NULL,
    PRIMARY KEY (activite_id, jour),
    FOREIGN KEY (activite_id) REFERENCES activites(activite_id) ON DELETE CASCADE
);


-------------------------------------------------------------------------------
-- Table de liaison "activites_allergies"
-- Stocke la liste des allergènes  pour une activité (gluten, lactose...)
CREATE TABLE activites_allergies (
    activite_id    INT   NOT NULL,
    allergie       TEXT  NOT NULL,
    PRIMARY KEY (activite_id, allergie),
    FOREIGN KEY (activite_id) REFERENCES activites(activite_id) ON DELETE CASCADE
);


-------------------------------------------------------------------------------
-- Table de liaison "activites_regimes"
-- Stocke la liste des régimes alimentaires pour une activité (vegetarien, halal...)
CREATE TABLE activites_regimes (
    activite_id    INT   NOT NULL,
    regime         TEXT  NOT NULL,
    PRIMARY KEY (activite_id, regime),
    FOREIGN KEY (activite_id) REFERENCES activites(activite_id) ON DELETE CASCADE
);


-------------------------------------------------------------------------------
-- Table de liaison "activites_modes_transport"
-- Stocke les modes de transport possibles pour l'activité (voiture, vélo...)
CREATE TABLE activites_modes_transport (
    activite_id     INT   NOT NULL,
    mode_transport  TEXT  NOT NULL,
    PRIMARY KEY (activite_id, mode_transport),
    FOREIGN KEY (activite_id) REFERENCES activites(activite_id) ON DELETE CASCADE
);


-------------------------------------------------------------------------------
-- Table de liaison "activites_langues"
-- Stocke les langues requises pour l'activité (francais, anglais...)
CREATE TABLE activites_langues (
    activite_id   INT   NOT NULL,
    langue        TEXT  NOT NULL,
    PRIMARY KEY (activite_id, langue),
    FOREIGN KEY (activite_id) REFERENCES activites(activite_id) ON DELETE CASCADE
);