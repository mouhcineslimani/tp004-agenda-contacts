-- PostgreSQL : à exécuter dans la base "contacts"
CREATE TABLE IF NOT EXISTS contact (
    id        SERIAL PRIMARY KEY,
    nom       VARCHAR(100) NOT NULL,
    telephone VARCHAR(30)  NOT NULL DEFAULT '',
    ville     VARCHAR(100) NOT NULL DEFAULT '',
    photo     VARCHAR(100) NOT NULL DEFAULT ''
);

-- Si la table "contact" existe déjà, ajouter seulement la colonne photo :
-- ALTER TABLE contact ADD COLUMN IF NOT EXISTS photo VARCHAR(100) NOT NULL DEFAULT '';

-- Comptes (mot de passe stocké sous forme d'empreinte PBKDF2) : créés depuis la page /contacts/inscription
CREATE TABLE IF NOT EXISTS utilisateur (
    id           SERIAL PRIMARY KEY,
    login        VARCHAR(30)  NOT NULL UNIQUE,
    mot_de_passe VARCHAR(200) NOT NULL
);

INSERT INTO contact (nom, telephone, ville) VALUES
    ('Amina Benali', '0612345678', 'Tanger'),
    ('Youssef El Idrissi', '0698765432', 'Rabat');
