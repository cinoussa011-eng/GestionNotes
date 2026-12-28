package ist.notes.ui;

import ist.notes.dao.Calculs;
import ist.notes.dao.Depot;
import ist.notes.metier.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class NotesPanel extends JPanel {
    private final Utilisateur enseignant;
    private final JComboBox<Matiere> listeMatieres = new JComboBox<>();
    private final JComboBox<Evaluation> listeEvaluations = new JComboBox<>();
    private final JTextField champRecherche = new JTextField(12);
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Matricule", "Nom", "Prénom", "Note /20"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return column == 3; }
    };
    private final JTable table = new JTable(modele);

    public NotesPanel(Utilisateur enseignant) {
        this.enseignant = enseignant;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(new JLabel("Matière")); haut.add(listeMatieres);
        haut.add(new JLabel("Évaluation")); haut.add(listeEvaluations);
        haut.add(new JLabel("Rechercher")); haut.add(champRecherche);
        JButton enregistrer = new JButton("Enregistrer les notes");
        enregistrer.addActionListener(e -> enregistrer());
        haut.add(enregistrer);

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(new JLabel("Laissez une cellule vide pour ne pas noter un étudiant. Notes comprises entre 0 et 20."),
                BorderLayout.SOUTH);

        for (Matiere m : Depot.get().matieres) {
            if (m.getLoginEnseignant().equals(enseignant.getLogin())) listeMatieres.addItem(m);
        }
        listeMatieres.addActionListener(e -> chargerEvaluations());
        listeEvaluations.addActionListener(e -> chargerEtudiants());
        champRecherche.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { chargerEtudiants(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { chargerEtudiants(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { chargerEtudiants(); }
        });
        chargerEvaluations();
    }

    private void chargerEvaluations() {
        listeEvaluations.removeAllItems();
        Matiere m = (Matiere) listeMatieres.getSelectedItem();
        if (m == null) {
            modele.setRowCount(0);
            return;
        }
        for (Evaluation ev : Depot.get().evaluations) {
            if (ev.getCodeMatiere().equals(m.getCode())) listeEvaluations.addItem(ev);
        }
        chargerEtudiants();
    }

    private void chargerEtudiants() {
        if (table.isEditing()) table.getCellEditor().cancelCellEditing();
        modele.setRowCount(0);
        Matiere m = (Matiere) listeMatieres.getSelectedItem();
        Evaluation ev = (Evaluation) listeEvaluations.getSelectedItem();
        if (m == null || ev == null) return;
        String filtre = champRecherche.getText().trim().toLowerCase();
        for (Etudiant e : Calculs.etudiantsDeClasse(m.getCodeClasse())) {
            String texte = (e.getMatricule() + " " + e.getNom() + " " + e.getPrenom()).toLowerCase();
            if (!filtre.isEmpty() && !texte.contains(filtre)) continue;
            Note n = Calculs.trouverNote(e.getMatricule(), ev.getId());
            modele.addRow(new Object[]{e.getMatricule(), e.getNom(), e.getPrenom(),
                    n == null ? "" : String.valueOf(n.getValeur())});
        }
    }

    private void enregistrer() {
        if (table.isEditing()) table.getCellEditor().stopCellEditing();
        Evaluation ev = (Evaluation) listeEvaluations.getSelectedItem();
        if (ev == null) {
            JOptionPane.showMessageDialog(this, "Aucune évaluation sélectionnée.",
                    "Saisie impossible", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // 1re passe : on valide tout avant d'enregistrer quoi que ce soit
        List<String[]> aEnregistrer = new ArrayList<>();
        for (int i = 0; i < modele.getRowCount(); i++) {
            String matricule = (String) modele.getValueAt(i, 0);
            String texte = String.valueOf(modele.getValueAt(i, 3)).trim().replace(',', '.');
            if (texte.isEmpty()) continue;
            double valeur;
            try {
                valeur = Double.parseDouble(texte);
            } catch (NumberFormatException ex) {
                erreur("Ligne " + (i + 1) + " : \"" + texte + "\" n'est pas un nombre.");
                return;
            }
            if (valeur < 0 || valeur > 20) {
                erreur("Ligne " + (i + 1) + " : la note doit être comprise entre 0 et 20.");
                return;
            }
            aEnregistrer.add(new String[]{matricule, String.valueOf(valeur)});
        }
        // 2e passe : enregistrement
        try {
            for (String[] ligne : aEnregistrer) {
                Calculs.enregistrerNote(ligne[0], ev.getId(), Double.parseDouble(ligne[1]));
            }
        } catch (NoteInvalideException ex) {
            erreur(ex.getMessage());
            return;
        }
        Depot.sauvegarderOuAlerter(this);
        JOptionPane.showMessageDialog(this, aEnregistrer.size() + " note(s) enregistrée(s).",
                "Succès", JOptionPane.INFORMATION_MESSAGE);
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Saisie invalide", JOptionPane.ERROR_MESSAGE);
    }
}