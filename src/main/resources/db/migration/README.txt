Migration V2
============
La gestion des comptes enregistre maintenant le nom et le prénom d'identité des utilisateurs non liés à une fiche professionnelle. Avant le premier démarrage avec cette version, sauvegardez la base puis exécutez une fois V2__utilisateur_identite.sql sur la base cible. Les colonnes sont NULL pour préserver les comptes existants ; aucun rôle, mot de passe ni lien médecin/infirmier n'est modifié. Hibernate reste en mode validate.
