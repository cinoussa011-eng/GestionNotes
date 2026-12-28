package ist.notes.ui;

import ist.notes.dao.Calculs;
import ist.notes.dao.Depot;
import ist.notes.metier.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

public class ReleveClassementPanel extends JPanel {
    // --- relevé ---
    private final JComboBox<Etudiant> listeEtudiants = new JComboBox<>();
    private final JComboBox<Periode> periodeReleve = new JComboBox<>(Periode.values());
    private final JTextArea zoneReleve = new JTextArea();

    // --- classement ---
    private final JComboBox<Classe> listeClasses = new JComboBox<>();
    private final JComboBox<Periode> periodeClassement = new JComboBox<>(Periode.values());
    private final JTextField champRecherche = new JTextField(12);
    private final DefaultTableModel modeleClassement = new DefaultTableModel(
            new String[]{"Rang", "Matricule", "Nom", "Prénom", "Moyenne /20", "Décision"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tableClassement = new JTable(modeleClassement);

    public ReleveClassementPanel() {
        setLayout(new BorderLayout());
        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Relevé de notes", panneauReleve());
        onglets.addTab("Classement d'une classe", panneauClassement());
        add(onglets, BorderLayout.CENTER);
        rafraichirListes();
    }

    private JPanel panneauReleve() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(new JLabel("Étudiant")); haut.add(listeEtudiants);
        haut.add(new JLabel("Période")); haut.add(periodeReleve);
        JButton afficher = new JButton("Afficher le relevé");
        JButton exporter = new JButton("Exporter (.txt)");
        afficher.addActionListener(e -> afficherReleve());
        exporter.addActionListener(e -> exporterReleve());
        haut.add(afficher); haut.add(exporter);
        zoneReleve.setEditable(false);
        zoneReleve.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        p.add(haut, BorderLayout.NORTH);
        p.add(new JScrollPane(zoneReleve), BorderLayout.CENTER);
        return p;
    }

    private JPanel panneauClassement() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(new JLabel("Classe")); haut.add(listeClasses);
        haut.add(new JLabel("Période")); haut.add(periodeClassement);
        haut.add(new JLabel("Rechercher")); haut.add(champRecherche);
        JButton afficher = new JButton("Afficher le classement");
        afficher.addActionListener(e -> afficherClassement());
        haut.add(afficher);
        p.add(haut, BorderLayout.NORTH);
        p.add(new JScrollPane(tableClassement), BorderLayout.CENTER);
        return p;
    }

    private void rafraichirListes() {
        listeEtudiants.removeAllItems();
        for (Etudiant e : Depot.get().etudiants) listeEtudiants.addItem(e);
        listeClasses.removeAllItems();
        for (Classe c : Depot.get().classes) listeClasses.addItem(c);
    }

    /** Construit le texte du relevé ; retourne null s'il n'y a aucune note. */
    private String construireTexte(Etudiant e, Periode p) {
        Releve r = Calculs.construireReleve(e, p);
        if (r.getMoyennesMatieres().isEmpty()) return null;
        StringBuilder sb = new StringBuilder();
        sb.append("RELEVÉ DE NOTES - ").append(p).append("\n");
        sb.append("Étudiant : ").append(e.getNom()).append(" ").append(e.getPrenom())
          .append(" (").append(e.getMatricule()).append(")\n");
        sb.append("Classe : ").append(e.getCodeClasse()).append("\n\n");
        sb.append(String.format("%-28s %6s %10s%n", "Matière", "Coeff.", "Moyenne"));
        for (Map.Entry<Matiere, Double> entree : r.getMoyennesMatieres().entrySet()) {
            sb.append(String.format("%-28s %6.1f %10.2f%n", entree.getKey().getIntitule(),
                    entree.getKey().getCoefficient(), entree.getValue()));
        }
        sb.append("\n");
        sb.append(String.format("Moyenne générale : %.2f / 20%n", r.getMoyenneGenerale()));
        sb.append("Décision : ").append(r.estAdmis() ? "ADMIS" : "AJOURNÉ").append("\n");
        return sb.toString();
    }

    private void afficherReleve() {
        Etudiant e = (Etudiant) listeEtudiants.getSelectedItem();
        if (e == null) {
            JOptionPane.showMessageDialog(this, "Aucun étudiant disponible.", "Relevé", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String texte = construireTexte(e, (Periode) periodeReleve.getSelectedItem());
        if (texte == null) {
            zoneReleve.setText("");
            JOptionPane.showMessageDialog(this, "Aucune note disponible pour cet étudiant sur cette période.",
                    "Relevé", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        zoneReleve.setText(texte);
        zoneReleve.setCaretPosition(0);
    }

    private void exporterReleve() {
        if (zoneReleve.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Affichez d'abord un relevé.", "Export", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser choix = new JFileChooser();
        Etudiant e = (Etudiant) listeEtudiants.getSelectedItem();
        choix.setSelectedFile(new File("releve_" + (e == null ? "etudiant" : e.getMatricule()) + ".txt"));
        if (choix.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            Files.write(choix.getSelectedFile().toPath(), zoneReleve.getText().getBytes(StandardCharsets.UTF_8));
            JOptionPane.showMessageDialog(this, "Relevé exporté.", "Export", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Export impossible : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void afficherClassement() {
        modeleClassement.setRowCount(0);
        Classe c = (Classe) listeClasses.getSelectedItem();
        if (c == null) return;
        List<Releve> classement = Calculs.classement(c.getCode(), (Periode) periodeClassement.getSelectedItem());
        if (classement.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucun étudiant dans cette classe.",
                    "Classement", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String filtre = champRecherche.getText().trim().toLowerCase();
        for (Releve r : classement) {
            Etudiant e = r.getEtudiant();
            String texte = (e.getMatricule() + " " + e.getNom() + " " + e.getPrenom()).toLowerCase();
            if (!filtre.isEmpty() && !texte.contains(filtre)) continue;
            boolean nonEvalue = r.getMoyennesMatieres().isEmpty();
            modeleClassement.addRow(new Object[]{
                    nonEvalue ? "-" : r.getRang(), e.getMatricule(), e.getNom(), e.getPrenom(),
                    nonEvalue ? "-" : String.format("%.2f", r.getMoyenneGenerale()),
                    nonEvalue ? "Non évalué" : (r.estAdmis() ? "Admis" : "Ajourné")});
        }
    }
}