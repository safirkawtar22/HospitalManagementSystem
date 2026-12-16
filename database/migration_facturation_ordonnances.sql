-- Migration : facturation (paiement) et ordonnances
-- A executer une seule fois sur la base hospital_db (MySQL 8 / MariaDB).
-- Ne supprime aucune donnee existante.

-- 1. Table paiement : colonnes utilisees par le module facturation
ALTER TABLE paiement ADD COLUMN numero_facture VARCHAR(50) NULL;
ALTER TABLE paiement ADD COLUMN date_emission DATETIME NULL;

UPDATE paiement SET numero_facture = CONCAT('FAC-', LPAD(id, 8, '0')) WHERE numero_facture IS NULL;
UPDATE paiement SET date_emission = COALESCE(date_paiement, NOW()) WHERE date_emission IS NULL;

ALTER TABLE paiement MODIFY numero_facture VARCHAR(50) NOT NULL;
ALTER TABLE paiement MODIFY date_emission DATETIME NOT NULL;
ALTER TABLE paiement ADD CONSTRAINT uk_paiement_numero_facture UNIQUE (numero_facture);

-- 2. Table ordonnance (une ordonnance par consultation)
CREATE TABLE IF NOT EXISTS ordonnance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_consultation BIGINT NOT NULL UNIQUE,
    numero_ordonnance VARCHAR(50) NOT NULL UNIQUE,
    date_creation DATETIME NOT NULL,
    statut VARCHAR(30) NOT NULL,
    date_validation DATETIME NULL,
    CONSTRAINT fk_ordonnance_consultation
        FOREIGN KEY (id_consultation) REFERENCES consultation(id)
) ENGINE=InnoDB;

-- 3. Table ligne_ordonnance (lignes de medicaments)
CREATE TABLE IF NOT EXISTS ligne_ordonnance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_ordonnance BIGINT NOT NULL,
    nom_medicament VARCHAR(150) NOT NULL,
    posologie VARCHAR(255) NOT NULL,
    duree VARCHAR(100) NULL,
    instructions TEXT NULL,
    CONSTRAINT fk_ligne_ordonnance_ordonnance
        FOREIGN KEY (id_ordonnance) REFERENCES ordonnance(id) ON DELETE CASCADE
) ENGINE=InnoDB;
