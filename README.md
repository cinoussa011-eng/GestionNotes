# Gestion des notes d'un institut - Groupe 3

Application de bureau Java (Swing) pour gérer les étudiants, les classes,
les matières, les évaluations et les notes, éditer les relevés,
établir le classement et consulter les statistiques.

Projet IST, Conception Orientée Objet et Java, 2026-2027.

## Prérequis
- JDK 27.0.1.1

## Compilation et lancement
Depuis la racine du projet, sous Windows PowerShell :

    javac -d out -encoding UTF-8 (Get-ChildItem -Recurse src -Filter *.java).FullName
    java -cp out ist.notes.ui.Main

Sous Linux ou macOS :

    javac -d out -encoding UTF-8 $(find src -name "*.java")
    java -cp out ist.notes.ui.Main

## Comptes de test

| Rôle | Identifiant | Mot de passe |
|---|---|---|
| Administrateur | Admin | Admin |
| Enseignant | KABORE | KABORE |

## Données
Elles sont enregistrées dans `data/notes.dat` et rechargées au démarrage.
Supprimer ce fichier remet l'application à son état initial.

## Architecture (`src/ist/notes`)
- `ui` : interfaces graphiques
- `metier` : classes du domaine
- `service` : calcul des moyennes et du classement
- `dao` : sauvegarde des données

## Membres du groupe 3
- COMPAORÉ Inoussa
- BELEM Hassane
- DIARRA Issa
- YAOGO Charles
- COULIBALY Sheïda