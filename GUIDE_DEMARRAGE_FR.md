# Guide de démarrage — Hospital Management System

## Prérequis

- Java 17 ou supérieur.
- IntelliJ IDEA avec prise en charge Maven.
- Laragon avec MySQL démarré.
- La base `hospital_db` et le schéma MySQL du projet déjà présents. L'application utilise `spring.jpa.hibernate.ddl-auto=validate` : elle vérifie le schéma, mais ne crée ni ne modifie les tables.

## Ouvrir et lancer le projet

1. Décompresser l'archive et ouvrir dans IntelliJ le dossier qui contient `pom.xml`.
2. Sélectionner Java 17 comme SDK du projet et laisser IntelliJ importer Maven.
3. Démarrer MySQL dans Laragon et vérifier que la base `hospital_db` contient les tables correspondant aux entités JPA.
4. Par défaut, l'application utilise `127.0.0.1:3306`, la base `hospital_db`, l'utilisateur `root` et un mot de passe vide. Si votre installation diffère, configurer `DB_URL`, `DB_USERNAME` et `DB_PASSWORD` dans **Run > Edit Configurations > Environment variables**. Ne pas ajouter ces secrets aux sources ni les partager.
5. Lancer `com.hospital.HospitalManagementSystemApplication` depuis IntelliJ puis ouvrir `http://localhost:8080`.

## Premier accès local

La page de connexion est commune à tous les rôles. Si, et seulement si, la table `utilisateur` ne contient aucun compte, l'initialiseur peut créer un compte administrateur à partir des variables d'environnement `HMS_BOOTSTRAP_ADMIN_LOGIN` et `HMS_BOOTSTRAP_ADMIN_PASSWORD`. Définissez-les uniquement dans la configuration locale d'IntelliJ, choisissez un mot de passe robuste, puis retirez-les après l'initialisation. Le mot de passe est stocké sous forme BCrypt.

Les comptes secrétaire, médecin et infirmier se créent ensuite depuis **Gestion des utilisateurs**. Les rôles médecin et infirmier nécessitent au préalable une fiche professionnelle existante et non déjà associée. Aucune inscription publique ni aucun compte de démonstration avec identifiants prévisibles n'est activé par défaut. Faites les essais sur une copie locale de la base et créez des comptes de démonstration propres à cette copie.

## Tests

Le projet contient des tests JUnit 5/Mockito ciblant les validations des comptes (rôles autorisés, association d'un médecin, hachage BCrypt pour un compte secrétaire). Depuis IntelliJ, exécuter le dossier `src/test/java` ou la configuration Maven `test`.

## Fonctions présentes et limites de cette livraison

Cette version reprend le projet fourni et inclut l'authentification par rôle, des tableaux de bord adaptés aux quatre rôles, l'administration des comptes (création, modification, activation/désactivation, association des fiches professionnelles), les restrictions d'accès aux routes, la portée des dossiers selon les affectations, des écrans patients et processus métier, et une identité visuelle commune. Les comptes sont gérés sans inscription libre; les salles sont consultables par le secrétariat.

Cette archive n'est pas certifiée pour des soins réels. Le projet d'origine ne contient pas de formulaire complet de gestion CRUD des médecins, infirmiers, salles, spécialités et disponibilités; ces écrans restent à développer pour une gestion intégrale depuis l'interface. Les règles métier présentes doivent être vérifiées par des tests d'intégration sur une base de test représentative avant présentation comme système entièrement validé. Ne pas y importer de données médicales réelles sans revue de sécurité, de confidentialité et de conformité.
