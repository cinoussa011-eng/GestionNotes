package ist.notes.dao;

import ist.notes.metier.*;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

public class Depot {
    private static final Path FICHIER = Paths.get("data", "notes.dat");
    private static Donnees donnees;

    private Depot() { }

    public static Donnees get() {
        if (donnees == null) {
            charger();
        }
        return donnees;
    }

    private static void charger() {
        if (Files.exists(FICHIER)) {
            try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(FICHIER))) {
                donnees = (Donnees) in.readObject();
                return;
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Lecture impossible, données réinitialisées : " + e.getMessage());
            }
        }
        donnees = new Donnees();
        initialiser();
        try {
            sauvegarder();
        } catch (IOException e) {
            System.err.println("Sauvegarde initiale impossible : " + e.getMessage());
        }
    }

    private static void initialiser() {
        donnees.utilisateurs.add(new Administrateur("Admin", "Admin", "Administrateur"));
        donnees.utilisateurs.add(new Enseignant("KABORE", "KABORE", "KABORE B Tanguy"));
        donnees.classes.add(new Classe("L3RSI", "Licence 3 Réseaux et Systèmes Informatiques"));
        donnees.matieres.add(new Matiere("JAVA", "Programmation Java", 3, "L3RSI", "KABORE"));
        donnees.matieres.add(new Matiere("MOO", "Méthode orientée objet", 2, "L3RSI", "KABORE"));
        donnees.etudiants.add(new Etudiant("E001", "KONE", "Awa", LocalDate.of(2004, 5, 12), "L3RSI"));
        donnees.etudiants.add(new Etudiant("E002", "TRAORE", "Moussa", LocalDate.of(2003, 9, 3), "L3RSI"));
    }

    public static void sauvegarder() throws IOException {
        Files.createDirectories(FICHIER.getParent());
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(FICHIER))) {
            out.writeObject(donnees);
        }
    }

    public static void sauvegarderOuAlerter(java.awt.Component parent) {
        try {
            sauvegarder();
        } catch (IOException e) {
            javax.swing.JOptionPane.showMessageDialog(parent,
                    "Impossible d'enregistrer les données : " + e.getMessage(),
                    "Erreur de sauvegarde", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }
}