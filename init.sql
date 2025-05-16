-- Suppression des tables et types existants
DROP TABLE IF EXISTS Participant CASCADE;
DROP TABLE IF EXISTS Regime CASCADE;
DROP TABLE IF EXISTS Allergie CASCADE;
DROP TABLE IF EXISTS ModeTransport CASCADE;
DROP TABLE IF EXISTS Langue CASCADE;
DROP TABLE IF EXISTS Activite CASCADE;

DROP TABLE IF EXISTS ParticipantDisponibilites CASCADE;
DROP TABLE IF EXISTS ParticipantIncompatibilites CASCADE;
DROP TABLE IF EXISTS ParticipantPreferences CASCADE;
DROP TABLE IF EXISTS ParticipantPreferencesAlimentaires CASCADE;
DROP TABLE IF EXISTS ParticipantAllergies CASCADE;
DROP TABLE IF EXISTS ParticipantModesTransport CASCADE;
DROP TABLE IF EXISTS ParticipantLangues CASCADE;
DROP TABLE IF EXISTS ActivitesPassees CASCADE;
DROP TABLE IF EXISTS ActiviteCreneaux CASCADE;
DROP TABLE IF EXISTS ActiviteAllergies CASCADE;
DROP TABLE IF EXISTS ActiviteRegimes CASCADE;
DROP TABLE IF EXISTS ActiviteModesTransport CASCADE;
DROP TABLE IF EXISTS ActiviteLangues CASCADE;

DROP TYPE IF EXISTS niveau_energie_enum CASCADE;
DROP TYPE IF EXISTS jour_semaine_enum CASCADE;
DROP TYPE IF EXISTS intensite_enum CASCADE;
DROP TYPE IF EXISTS lieu_activite_enum CASCADE;

-- Types énumérés

-- Liste des niveaux d'énergie possibles (faible, moyen, élevé)
CREATE TYPE niveau_energie_enum AS ENUM (
    'faible', 'moyen', 'eleve'
);

-- Liste des jours de la semaine
CREATE TYPE jour_semaine_enum AS ENUM (
    'lundi', 'mardi', 'mercredi', 'jeudi', 'vendredi', 'samedi', 'dimanche'
);

CREATE TYPE intensite_enum AS ENUM (
    'calme', 'moyen', 'actif', 'dynamique'
);

CREATE TYPE lieu_activite_enum AS ENUM (
    'interieur', 'exterieur'
);

-- Fonction commune pour mettre à jour updated_at
CREATE OR REPLACE FUNCTION trg_set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at := NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Tables

-- Participants
CREATE TABLE Participant (
    participant_id SERIAL PRIMARY KEY,
    nom TEXT NOT NULL UNIQUE,
    budget INT NOT NULL CHECK (budget >= 0),
    distance INT NOT NULL CHECK (distance >= 0),
    temps_libre INT NOT NULL CHECK (temps_libre >= 0),
    niveau_energie niveau_energie_enum NOT NULL,
    age INT NOT NULL CHECK (age >= 0),
    participation_max_semaine INT NOT NULL CHECK (participation_max_semaine >= 0),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ NULL
);

CREATE TRIGGER trg_participant_updated
BEFORE INSERT OR UPDATE ON Participant
FOR EACH ROW EXECUTE PROCEDURE trg_set_updated_at();

-- Liste des régimes possibles (vegetarien, sans gluten, ...)
CREATE TABLE Regime (
    regime_id SERIAL PRIMARY KEY,
    nom TEXT NOT NULL UNIQUE,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ NULL
);

CREATE TRIGGER trg_regime_updated
BEFORE INSERT OR UPDATE ON Regime
FOR EACH ROW EXECUTE PROCEDURE trg_set_updated_at();

-- Liste des allergies alimentaires possibles (gluten, lactose, ...)
CREATE TABLE Allergie (
    allergie_id SERIAL PRIMARY KEY,
    nom TEXT NOT NULL UNIQUE,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ NULL
);

CREATE TRIGGER trg_allergie_updated
BEFORE INSERT OR UPDATE ON Allergie
FOR EACH ROW EXECUTE PROCEDURE trg_set_updated_at();

-- Liste des modes de transport possibles (voiture, vélo, ...)
CREATE TABLE ModeTransport (
    mode_transport_id SERIAL PRIMARY KEY,
    nom TEXT NOT NULL UNIQUE,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ NULL
);

CREATE TRIGGER trg_mode_transport_updated
BEFORE INSERT OR UPDATE ON ModeTransport
FOR EACH ROW EXECUTE PROCEDURE trg_set_updated_at();

-- Liste des langues parlées possibles (français, anglais, ...)
CREATE TABLE Langue (
    langue_id SERIAL PRIMARY KEY,
    nom TEXT NOT NULL UNIQUE,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ NULL
);

CREATE TRIGGER trg_langue_updated
BEFORE INSERT OR UPDATE ON Langue
FOR EACH ROW EXECUTE PROCEDURE trg_set_updated_at();

-- Activités
CREATE TABLE Activite (
    activite_id SERIAL PRIMARY KEY,
    nom TEXT NOT NULL UNIQUE,
    prix INT NOT NULL CHECK (prix >= 0),
    priorite INT NOT NULL CHECK (priorite >= 0),
    duree INT NOT NULL CHECK (duree >= 0),
    intensite intensite_enum NOT NULL,
    lieu lieu_activite_enum NOT NULL,
    energie_min niveau_energie_enum NOT NULL,
    distance_moyenne INT NOT NULL CHECK (distance_moyenne >= 0),
    participation_max_pers INT NOT NULL CHECK (participation_max_pers >= 0),
    age_min INT NOT NULL CHECK (age_min >= 0),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ NULL
);

CREATE TRIGGER trg_activite_updated
BEFORE INSERT OR UPDATE ON Activite
FOR EACH ROW EXECUTE PROCEDURE trg_set_updated_at();

-- Table de jointure pour les jours de la semaine où les participants sont disponibles
CREATE TABLE ParticipantDisponibilites (
    participant_id INT NOT NULL REFERENCES Participant(participant_id) ON DELETE CASCADE,
    jour jour_semaine_enum NOT NULL,
    PRIMARY KEY (participant_id, jour)
);

-- Table de jointure pour lister les participants incompatibles
-- (p1 ne peut pas faire d'activité avec p2).
CREATE TABLE ParticipantIncompatibilites (
    p1_id INT NOT NULL REFERENCES Participant(participant_id) ON DELETE CASCADE,
    p2_id INT NOT NULL REFERENCES Participant(participant_id) ON DELETE CASCADE,
    PRIMARY KEY (p1_id, p2_id),
    CHECK (p1_id <> p2_id)
);

-- Table de jointure pour lister les activités que le participant souhaite faire en priorité
CREATE TABLE ParticipantPreferences (
    participant_id INT NOT NULL REFERENCES Participant(participant_id) ON DELETE CASCADE,
    activite_id INT NOT NULL REFERENCES Activite(activite_id) ON DELETE CASCADE,
    PRIMARY KEY (participant_id, activite_id)
);

-- Table de jointure pour lister les régimes alimentaires du participant
CREATE TABLE ParticipantPreferencesAlimentaires (
    participant_id INT NOT NULL REFERENCES Participant(participant_id) ON DELETE CASCADE,
    regime_id INT NOT NULL REFERENCES Regime(regime_id) ON DELETE CASCADE,
    PRIMARY KEY (participant_id, regime_id)
);

-- Table de jointure pour lister les allergies alimentaires du participant
CREATE TABLE ParticipantAllergies (
    participant_id INT NOT NULL REFERENCES Participant(participant_id) ON DELETE CASCADE,
    allergie_id INT NOT NULL REFERENCES Allergie(allergie_id) ON DELETE CASCADE,
    PRIMARY KEY (participant_id, allergie_id)
);

-- Table de jointure pour lister les modes de transport utilisés par le participant
CREATE TABLE ParticipantModesTransport (
    participant_id INT NOT NULL REFERENCES Participant(participant_id) ON DELETE CASCADE,
    mode_transport_id INT NOT NULL REFERENCES ModeTransport(mode_transport_id) ON DELETE CASCADE,
    PRIMARY KEY (participant_id, mode_transport_id)
);

-- Table de jointure pour lister les langues parlées par le participant
CREATE TABLE ParticipantLangues (
    participant_id INT NOT NULL REFERENCES Participant(participant_id) ON DELETE CASCADE,
    langue_id INT NOT NULL REFERENCES Langue(langue_id) ON DELETE CASCADE,
    PRIMARY KEY (participant_id, langue_id)
);

-- Liste des activités déjà pratiquées par le participant cette semaine
CREATE TABLE ActivitesPassees (
    participant_id INT NOT NULL REFERENCES Participant(participant_id) ON DELETE CASCADE,
    activite_id INT NOT NULL REFERENCES Activite(activite_id) ON DELETE CASCADE,
    PRIMARY KEY (participant_id, activite_id)
);

-- Table de jointure pour lister les jours de la semaine où l'on peut faire l'activité
CREATE TABLE ActiviteCreneaux (
    activite_id INT NOT NULL REFERENCES Activite(activite_id) ON DELETE CASCADE,
    jour jour_semaine_enum NOT NULL,
    PRIMARY KEY (activite_id, jour)
);

-- Table de jointure pour lister les allergies alimentaires éventuelles pour une activité
CREATE TABLE ActiviteAllergies (
    activite_id INT NOT NULL REFERENCES Activite(activite_id) ON DELETE CASCADE,
    allergie_id INT NOT NULL REFERENCES Allergie(allergie_id) ON DELETE CASCADE,
    PRIMARY KEY (activite_id, allergie_id)
);

-- Table de jointure pour lister les régimes alimentaires éventuels pour une activité
CREATE TABLE ActiviteRegimes (
    activite_id INT NOT NULL REFERENCES Activite(activite_id) ON DELETE CASCADE,
    regime_id INT NOT NULL REFERENCES Regime(regime_id) ON DELETE CASCADE,
    PRIMARY KEY (activite_id, regime_id)
);

-- Table de jointure pour lister les modes de transport possibles pour se rendre à l'activité
CREATE TABLE ActiviteModesTransport (
    activite_id INT NOT NULL REFERENCES Activite(activite_id) ON DELETE CASCADE,
    mode_transport_id INT NOT NULL REFERENCES ModeTransport(mode_transport_id) ON DELETE CASCADE,
    PRIMARY KEY (activite_id, mode_transport_id)
);

-- Table de jointure pour lister les langues parlées requises pour une activité
CREATE TABLE ActiviteLangues (
    activite_id INT NOT NULL REFERENCES Activite(activite_id) ON DELETE CASCADE,
    langue_id INT NOT NULL REFERENCES Langue(langue_id) ON DELETE CASCADE,
    PRIMARY KEY (activite_id, langue_id)
);