# Mini-projet JavaFX – JDBC – Gestion Académique

## 1. Présentation
Ce projet est une application JavaFX permettant la gestion d’un établissement académique.
Il permet de gérer :
- Les filières
- Les élèves
- Les dossiers administratifs (relation 1–1)

L’application utilise JavaFX pour l’interface graphique et JDBC pour l’accès à la base de données MySQL.

---

## 2. Architecture du projet

L’application est organisée selon une architecture en couches :

- **Model** : classes métier (Eleve, Filiere, DossierAdministratif)
- **DAO** : accès aux données (interfaces + implémentations JDBC)
- **Controller** : logique de l’interface JavaFX
- **View (FXML)** : interfaces graphiques
- **Utils** : classes utilitaires (DBConnection, FxAlert)

Cette architecture respecte la séparation des responsabilités (MVC).

---

## 3. Choix techniques

- **Java 17**
- **JavaFX**
- **MySQL**
- **JDBC**
- **FXML** pour les vues
- **DAO Pattern** pour l’accès aux données

Ces choix permettent une application modulaire, maintenable et évolutive.

---

## 4. Fonctionnalités principales

### Gestion des Filières
- Ajouter / Modifier / Supprimer une filière
- Affecter des cours à une filière

### Gestion des Élèves
- CRUD des élèves
- Association à une filière
- Gestion du statut (Actif, Suspendu)

### Gestion des Dossiers Administratifs
- Un seul dossier par élève (relation 1–1)
- Ajout, modification et suppression
- Liste des dossiers avec informations de l’élève

---

## 5. Difficultés rencontrées

- Configuration de JavaFX avec IntelliJ
- Gestion des relations (1–1 et N–N)
- Synchronisation TableView ↔ Formulaire
- Gestion des exceptions JDBC
- Chargement correct des fichiers FXML

Ces difficultés ont été résolues par une meilleure structuration du code et l’utilisation de bonnes pratiques (DAO, MVC).

---

## 6. Lancement de l’application

1. Importer le script SQL dans MySQL
2. Modifier les paramètres de connexion dans `DBConnection.java`
3. Lancer la classe principale JavaFX

---

## 7. Auteur
- Nom : **Rahma Elyahyai**
- Filière : **GINF**
- Établissement : **ENSA**
