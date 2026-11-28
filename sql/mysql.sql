-- MySQL : à exécuter dans la base "agenda"
CREATE TABLE IF NOT EXISTS contact (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nom       VARCHAR(100) NOT NULL,
    telephone VARCHAR(30)  NOT NULL DEFAULT '',
    ville     VARCHAR(100) NOT NULL DEFAULT '',
    photo     VARCHAR(100) NOT NULL DEFAULT ''
);

-- Si la table "contact" existe déjà, ajouter seulement la colonne photo :
-- ALTER TABLE contact ADD COLUMN photo VARCHAR(100) NOT NULL DEFAULT '';

CREATE TABLE IF NOT EXISTS utilisateur (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    login        VARCHAR(30)  NOT NULL UNIQUE,
    mot_de_passe VARCHAR(200) NOT NULL
);
