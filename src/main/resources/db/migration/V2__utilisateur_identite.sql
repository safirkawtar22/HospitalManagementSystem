-- Migration additive : conserve les comptes et relations existants.
-- À exécuter une seule fois sur la base hospital_db avant le démarrage de la version V2.
ALTER TABLE utilisateur
    ADD COLUMN nom VARCHAR(100) NULL,
    ADD COLUMN prenom VARCHAR(100) NULL;
