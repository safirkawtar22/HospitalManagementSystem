-- Rattrapage des factures existantes (table paiement).
-- A executer une seule fois sur hospital_db, APRES avoir ajoute les colonnes numero_facture et date_emission.
-- Ne supprime aucune donnee.

-- 1. Numero de facture pour les lignes qui n'en ont pas encore
UPDATE paiement
SET numero_facture = CONCAT('FAC-', LPAD(id, 8, '0'))
WHERE numero_facture IS NULL;

-- 2. Date d'emission : date du paiement si elle existe, sinon date actuelle
UPDATE paiement
SET date_emission = COALESCE(date_paiement, NOW())
WHERE date_emission IS NULL;

-- 3. Verification : doit retourner 0 ligne avant de passer a l'etape 4
SELECT id, numero_facture, date_emission, montant
FROM paiement
WHERE numero_facture IS NULL OR date_emission IS NULL;

-- 4. Contraintes obligatoires (a executer seulement si la verification est vide)
ALTER TABLE paiement MODIFY numero_facture VARCHAR(50) NOT NULL;
ALTER TABLE paiement MODIFY date_emission DATETIME NOT NULL;

-- 5. Montant manquant (ligne sans montant) : a completer manuellement avec le vrai tarif, par exemple :
-- UPDATE paiement SET montant = 0.00 WHERE montant IS NULL;   -- uniquement si ce montant est reel
