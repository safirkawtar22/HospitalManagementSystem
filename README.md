# HospitalManagementSystem

Application pédagogique de gestion hospitalière construite avec Java 17, Spring Boot 3, Maven, Thymeleaf, Spring Security et MySQL. Le modèle correspond aux 13 tables fournies. Le projet ne crée aucune base et Hibernate est configuré en `validate` pour éviter toute modification destructive du schéma.

## Prérequis
- JDK 17 (vérifier `java -version`)
- IntelliJ IDEA avec prise en charge Maven
- Laragon avec MySQL démarré et la base `hospital_db` déjà créée
- Schéma SQL compatible avec celui fourni dans le sujet

## Connexion à Laragon
Les valeurs par défaut correspondent à votre configuration Laragon : hôte `127.0.0.1`, port `3306`, base `hospital_db`, utilisateur `root`, mot de passe vide. La valeur est configurée dans `src/main/resources/application.properties`. Vous pouvez la remplacer par les variables d'environnement `DB_URL`, `DB_USERNAME` et `DB_PASSWORD` si nécessaire. Ne publiez jamais d'identifiants de production.

## Lancement dans IntelliJ IDEA
1. Décompresser `HospitalManagementSystem.zip`.
2. Dans IntelliJ, choisir **Open** et sélectionner le dossier contenant `pom.xml`.
3. Configurer le Project SDK sur Java 17 et attendre l'import Maven.
4. Démarrer MySQL dans Laragon.
5. Vérifier que `hospital_db` existe, puis lancer `HospitalManagementSystemApplication`.
6. Ouvrir `http://localhost:8080`.

## Connexion utilisateur
La connexion est reliée à la table `utilisateur` et les mots de passe sont vérifiés avec BCrypt. Le champ `role` contient `ADMIN`, `SECRETAIRE`, `MEDECIN` ou `INFIRMIER` (le préfixe `ROLE_` est également accepté).

Si la table `utilisateur` est vide, définissez `HMS_BOOTSTRAP_ADMIN_LOGIN` et `HMS_BOOTSTRAP_ADMIN_PASSWORD` dans la configuration **Run > Edit Configurations > Environment variables** d’IntelliJ avant le premier lancement. L’application crée alors un compte ADMIN avec un mot de passe BCrypt. Choisissez un mot de passe fort ; ne réutilisez pas ces identifiants en production. Si un utilisateur existe déjà, cette initialisation ne modifie aucune donnée.

## Structure
Le projet comprend les entités des 13 tables, les repositories et services CRUD, une classe abstraite `Personne` (sans table supplémentaire), ainsi que Spring Security avec restrictions par rôle. Les pages web incluent le tableau de bord, le CRUD patient avec désactivation et dossier/historique, la consultation des répertoires de référence, la planification/confirmation/annulation des rendez-vous, les consultations, les opérations avec infirmiers, et le suivi des paiements. La couche métier contrôle les plages horaires du médecin, les types de salles, les chevauchements de médecin/patient/salle/infirmier, la spécialité des infirmiers, les rendez-vous confirmés et la création du paiement non réglé à la clôture d’un acte.

Les écrans complets d’ajout/modification des médecins, infirmiers, salles, spécialités et disponibilités hebdomadaires, ainsi que la modification d’un rendez-vous déjà planifié, restent à compléter. Les règles sont un socle pédagogique à tester sur une copie de votre base avant toute utilisation.

## Schéma et règles de gestion
Les entités suivent les noms des tables/colonnes du schéma fourni. Les clés étrangères sont représentées avec les associations JPA. `OperationInfirmier` utilise une clé composite. `ddl-auto=validate` impose que la structure existante corresponde aux mappings : en cas d'erreur au démarrage, comparez les colonnes (notamment dates, noms et contraintes) avant tout changement. Faites une sauvegarde avant de modifier la base.

> Ce code est un socle pédagogique, pas un logiciel médical certifié. Ne l'utilisez pas pour traiter des données réelles de patients sans audit de sécurité, tests, gestion des autorisations et validation réglementaire.
