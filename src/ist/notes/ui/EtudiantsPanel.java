package ist.notes.ui;

import ist.notes.dao.Calculs;
import ist.notes.dao.Depot;
import ist.notes.metier.Classe;
import ist.notes.metier.Etudiant;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class EtudiantsPanel extends JPanel {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final JTextField champMatricule = new JTextField(10);
    private final JTextField champNom = new JTextField(12);
    private final JTextField champPrenom = new JTextField(12);
    private final JTextField champDate = new JTextField(10);
    private final JComboBox<Classe> listeClasses = new JComboBox<>();
    private final JTextField champRecherche = new JTextField(15);
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Matricule", "Nom", "Prénom", "Naissance", "Classe"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(modele);

    public EtudiantsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(0, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Fiche étudiant"));
        form.add(new JLabel("Matricule")); form.add(champMatricule);
        form.add(new JLabel("Nom")); form.add(champNom);
        form.add(new JLabel("Prénom")); form.add(champPrenom);
        form.add(new JLabel("Naissance (jj/mm/aaaa)")); form.add(champDate);
        form.add(new JLabel("Classe")); form.add(listeClasses);

        JButton ajouter = new JButton("Ajouter");
        JButton modifier = new JButton("Modifier");
        JButton supprimer = new JButton("Supprimer");
        JButton vider = new JButton("Vider");
        ajouter.addActionListener(e -> ajouter());
        modifier.addActionListener(e -> modifier());
        supprimer.addActionListener(e -> supprimer());
        vider.addActionListener(e -> viderFormulaire());
        form.add(ajouter); form.add(modifier); form.add(supprimer); form.add(vider);

        JPanel recherche = new JPanel(new FlowLayout(FlowLayout.LEFT));
        recherche.add(new JLabel("Rechercher (matricule, nom, prénom) :"));
        recherche.add(champRecherche);
        JButton bRech = new JButton("Rechercher");
        bRech.addActionListener(e -> remplirTable());
        recherche.add(bRech);

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(form, BorderLayout.NORTH);
        haut.add(recherche, BorderLayout.SOUTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chargerSelection();
        });

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        rafraichirClasses();
        remplirTable();
    }

    private void rafraichirClasses() {
        listeClasses.removeAllItems();
        for (Classe c : Depot.get().classes) listeClasses.addItem(c);
    }

    private void remplirTable() {
        modele.setRowCount(0);
        String filtre = champRecherche.getText().trim().toLowerCase();
        for (Etudiant e : Depot.get().etudiants) {
            String texte = (e.getMatricule() + " " + e.getNom() + " " + e.getPrenom()).toLowerCase();
            if (filtre.isEmpty() || texte.contains(filtre)) {
                modele.addRow(new Object[]{e.getMatricule(), e.getNom(), e.getPrenom(),
                        e.getDateNaissance().format(FORMAT), e.getCodeClasse()});
            }
        }
    }

    private void chargerSelection() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) return;
        Etudiant e = Calculs.trouverEtudiant((String) modele.getValueAt(ligne, 0));
        if (e == null) return;
        champMatricule.setText(e.getMatricule());
        champMatricule.setEditable(false);
        champNom.setText(e.getNom());
        champPrenom.setText(e.getPrenom());
        champDate.setText(e.getDateNaissance().format(FORMAT));
        Classe c = Calculs.trouverClasse(e.getCodeClasse());
        if (c != null) listeClasses.setSelectedItem(c);
    }

    private void viderFormulaire() {
        champMatricule.setText("");
        champMatricule.setEditable(true);
        champNom.setText("");
        champPrenom.setText("");
        champDate.setText("");
        table.clearSelection();
    }

    /** Valide les champs ; retourne l'étudiant construit ou null (message déjà affiché). */
    private Etudiant lireFormulaire() {
        String matricule = champMatricule.getText().trim();
        String nom = champNom.getText().trim();
        String prenom = champPrenom.getText().trim();
        String date = champDate.getText().trim();
        Classe classe = (Classe) listeClasses.getSelectedItem();
        if (matricule.isEmpty() || nom.isEmpty() || prenom.isEmpty() || date.isEmpty()) {
            erreur("Tous les champs sont obligatoires.");
            return null;
        }
        if (classe == null) {
            erreur("Créez d'abord une classe (onglet Classes et matières).");
            return null;
        }
        LocalDate naissance;
        try {
            naissance = LocalDate.parse(date, FORMAT);
        } catch (DateTimeParseException ex) {
            erreur("Date invalide. Format attendu : jj/mm/aaaa (ex. 25/12/2003).");
            return null;
        }
        if (naissance.isAfter(LocalDate.now())) {
            erreur("La date de naissance ne peut pas être dans le futur.");
            return null;
        }
        return new Etudiant(matricule, nom, prenom, naissance, classe.getCode());
    }

    private void ajouter() {
        Etudiant e = lireFormulaire();
        if (e == null) return;
        if (Calculs.trouverEtudiant(e.getMatricule()) != null) {
            erreur("Ce matricule existe déjà.");
            return;
        }
        Depot.get().etudiants.add(e);
        Depot.sauvegarderOuAlerter(this);
        remplirTable();
        viderFormulaire();
    }

    private void modifier() {
        Etudiant nouveau = lireFormulaire();
        if (nouveau == null) return;
        int index = -1;
        for (int i = 0; i < Depot.get().etudiants.size(); i++) {
            if (Depot.get().etudiants.get(i).getMatricule().equals(nouveau.getMatricule())) index = i;
        }
        if (index < 0) {
            erreur("Sélectionnez d'abord un étudiant dans la liste.");
            return;
        }
        Depot.get().etudiants.set(index, nouveau);
        Depot.sauvegarderOuAlerter(this);
        remplirTable();
        viderFormulaire();
    }

    private void supprimer() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            erreur("Sélectionnez un étudiant à supprimer.");
            return;
        }
        String matricule = (String) modele.getValueAt(ligne, 0);
        int choix = JOptionPane.showConfirmDialog(this,
                "Supprimer l'étudiant " + matricule + " et toutes ses notes ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (choix != JOptionPane.YES_OPTION) return;
        Depot.get().etudiants.removeIf(e -> e.getMatricule().equals(matricule));
        Depot.get().notes.removeIf(n -> n.getMatriculeEtudiant().equals(matricule));
        Depot.sauvegarderOuAlerter(this);
        remplirTable();
        viderFormulaire();
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Saisie invalide", JOptionPane.WARNING_MESSAGE);
    }
}