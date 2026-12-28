package ist.notes.ui;

import ist.notes.dao.Calculs;
import ist.notes.dao.Depot;
import ist.notes.metier.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ClassesMatieresPanel extends JPanel {
    private final JTextField champCodeClasse = new JTextField(8);
    private final JTextField champLibelle = new JTextField(16);
    private final DefaultTableModel modeleClasses = modele("Code", "Libellé");
    private final JTable tableClasses = new JTable(modeleClasses);

    private final JTextField champCodeMatiere = new JTextField(8);
    private final JTextField champIntitule = new JTextField(14);
    private final JTextField champCoeff = new JTextField(4);
    private final JComboBox<Classe> listeClasses = new JComboBox<>();
    private final JComboBox<String> listeEnseignants = new JComboBox<>();
    private final DefaultTableModel modeleMatieres =
            modele("Code", "Intitulé", "Coeff.", "Classe", "Enseignant");
    private final JTable tableMatieres = new JTable(modeleMatieres);

    public ClassesMatieresPanel() {
        setLayout(new GridLayout(1, 2, 10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formClasse = new JPanel(new GridLayout(0, 2, 6, 6));
        formClasse.add(new JLabel("Code")); formClasse.add(champCodeClasse);
        formClasse.add(new JLabel("Libellé")); formClasse.add(champLibelle);
        formClasse.add(bouton("Ajouter", this::ajouterClasse));
        formClasse.add(bouton("Modifier", this::modifierClasse));
        formClasse.add(bouton("Supprimer", this::supprimerClasse));
        formClasse.add(bouton("Vider", this::rafraichir));
        add(bloc("Classes", formClasse, tableClasses));

        JPanel formMatiere = new JPanel(new GridLayout(0, 2, 6, 6));
        formMatiere.add(new JLabel("Code")); formMatiere.add(champCodeMatiere);
        formMatiere.add(new JLabel("Intitulé")); formMatiere.add(champIntitule);
        formMatiere.add(new JLabel("Coeff.")); formMatiere.add(champCoeff);
        formMatiere.add(new JLabel("Classe")); formMatiere.add(listeClasses);
        formMatiere.add(new JLabel("Enseignant")); formMatiere.add(listeEnseignants);
        formMatiere.add(bouton("Ajouter", () -> enregistrerMatiere(false)));
        formMatiere.add(bouton("Modifier", () -> enregistrerMatiere(true)));
        formMatiere.add(bouton("Supprimer", this::supprimerMatiere));
        formMatiere.add(bouton("Vider", this::rafraichir));
        add(bloc("Matières", formMatiere, tableMatieres));

        tableClasses.getSelectionModel().addListSelectionListener(e -> choisirClasse());
        tableMatieres.getSelectionModel().addListSelectionListener(e -> choisirMatiere());
        rafraichir();
    }

    private static DefaultTableModel modele(String... colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private JButton bouton(String texte, Runnable action) {
        JButton b = new JButton(texte);
        b.addActionListener(e -> action.run());
        return b;
    }

    private JPanel bloc(String titre, JPanel form, JTable table) {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createTitledBorder(titre));
        p.add(form, BorderLayout.NORTH);
        p.add(Theme.avecRecherche(table), BorderLayout.CENTER);
        return p;
    }

    private void rafraichir() {
        modeleClasses.setRowCount(0);
        modeleMatieres.setRowCount(0);
        listeClasses.removeAllItems();
        listeEnseignants.removeAllItems();
        for (Classe c : Depot.get().classes) {
            modeleClasses.addRow(new Object[]{c.getCode(), c.getLibelle()});
            listeClasses.addItem(c);
        }
        for (Utilisateur u : Depot.get().utilisateurs) {
            if (u instanceof Enseignant) listeEnseignants.addItem(u.getLogin());
        }
        for (Matiere m : Depot.get().matieres) {
            modeleMatieres.addRow(new Object[]{m.getCode(), m.getIntitule(), m.getCoefficient(),
                    m.getCodeClasse(), m.getLoginEnseignant()});
        }
        for (JTextField champ : new JTextField[]{champCodeClasse, champLibelle,
                champCodeMatiere, champIntitule, champCoeff}) {
            champ.setText("");
        }
        champCodeClasse.setEditable(true);
        champCodeMatiere.setEditable(true);
    }

    private void choisirClasse() {
        int ligne = tableClasses.getSelectedRow();
        if (ligne < 0) return;
        champCodeClasse.setText((String) tableClasses.getValueAt(ligne, 0));
        champCodeClasse.setEditable(false);
        champLibelle.setText((String) tableClasses.getValueAt(ligne, 1));
    }

    private void choisirMatiere() {
        int ligne = tableMatieres.getSelectedRow();
        if (ligne < 0) return;
        Matiere m = Calculs.trouverMatiere((String) tableMatieres.getValueAt(ligne, 0));
        champCodeMatiere.setText(m.getCode());
        champCodeMatiere.setEditable(false);
        champIntitule.setText(m.getIntitule());
        champCoeff.setText(String.valueOf(m.getCoefficient()));
        listeClasses.setSelectedItem(Calculs.trouverClasse(m.getCodeClasse()));
        listeEnseignants.setSelectedItem(m.getLoginEnseignant());
    }

    private void ajouterClasse() {
        String code = champCodeClasse.getText().trim();
        String libelle = champLibelle.getText().trim();
        if (code.isEmpty() || libelle.isEmpty()) { alerte("Code et libellé obligatoires."); return; }
        if (Calculs.trouverClasse(code) != null) { alerte("Ce code existe déjà."); return; }
        Depot.get().classes.add(new Classe(code, libelle));
        sauver();
    }

    private void modifierClasse() {
        Classe c = Calculs.trouverClasse(champCodeClasse.getText().trim());
        String libelle = champLibelle.getText().trim();
        if (c == null || libelle.isEmpty()) { alerte("Sélectionnez une classe et saisissez un libellé."); return; }
        c.setLibelle(libelle);
        sauver();
    }

    private void supprimerClasse() {
        String code = champCodeClasse.getText().trim();
        if (Calculs.trouverClasse(code) == null) { alerte("Sélectionnez une classe."); return; }
        if (!Calculs.etudiantsDeClasse(code).isEmpty() || !Calculs.matieresDeClasse(code).isEmpty()) {
            alerte("Cette classe contient des étudiants ou des matières.");
            return;
        }
        Depot.get().classes.removeIf(c -> c.getCode().equals(code));
        sauver();
    }

    private void enregistrerMatiere(boolean modification) {
        String code = champCodeMatiere.getText().trim();
        String intitule = champIntitule.getText().trim();
        Classe classe = (Classe) listeClasses.getSelectedItem();
        String enseignant = (String) listeEnseignants.getSelectedItem();
        if (code.isEmpty() || intitule.isEmpty() || classe == null || enseignant == null) {
            alerte("Tous les champs sont obligatoires.");
            return;
        }
        double coeff;
        try {
            coeff = Double.parseDouble(champCoeff.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            alerte("Le coefficient doit être un nombre.");
            return;
        }
        if (coeff <= 0) { alerte("Le coefficient doit être positif."); return; }

        Matiere ancienne = Calculs.trouverMatiere(code);
        Matiere nouvelle = new Matiere(code, intitule, coeff, classe.getCode(), enseignant);
        if (!modification) {
            if (ancienne != null) { alerte("Ce code existe déjà."); return; }
            Depot.get().matieres.add(nouvelle);
        } else {
            if (ancienne == null) { alerte("Sélectionnez une matière."); return; }
            if (!ancienne.getCodeClasse().equals(classe.getCode()) && aDesEvaluations(code)) {
                alerte("Impossible de changer la classe : la matière a des évaluations.");
                return;
            }
            Depot.get().matieres.set(Depot.get().matieres.indexOf(ancienne), nouvelle);
        }
        sauver();
    }

    private void supprimerMatiere() {
        String code = champCodeMatiere.getText().trim();
        if (Calculs.trouverMatiere(code) == null) { alerte("Sélectionnez une matière."); return; }
        if (aDesEvaluations(code)) { alerte("Cette matière a des évaluations."); return; }
        Depot.get().matieres.removeIf(m -> m.getCode().equals(code));
        sauver();
    }

    private boolean aDesEvaluations(String codeMatiere) {
        return Depot.get().evaluations.stream().anyMatch(ev -> ev.getCodeMatiere().equals(codeMatiere));
    }

    private void sauver() {
        Depot.sauvegarderOuAlerter(this);
        rafraichir();
    }

    private void alerte(String message) {
        JOptionPane.showMessageDialog(this, message, "Saisie invalide", JOptionPane.WARNING_MESSAGE);
    }
}