package ist.notes.ui;

import ist.notes.dao.Calculs;
import ist.notes.dao.Depot;
import ist.notes.metier.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class EvaluationsPanel extends JPanel {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final JComboBox<Matiere> listeMatieres = new JComboBox<>();
    private final JComboBox<String> listeTypes = new JComboBox<>(new String[]{"Devoir", "Examen"});
    private final JComboBox<Periode> listePeriodes = new JComboBox<>(Periode.values());
    private final JTextField champIntitule = new JTextField(14);
    private final JTextField champDate = new JTextField(10);
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Id", "Type", "Intitulé", "Date", "Période", "Matière", "Coeff."}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(modele);

    public EvaluationsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(0, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Évaluation"));
        form.add(new JLabel("Matière")); form.add(listeMatieres);
        form.add(new JLabel("Type")); form.add(listeTypes);
        form.add(new JLabel("Période")); form.add(listePeriodes);
        form.add(new JLabel("Intitulé")); form.add(champIntitule);
        form.add(new JLabel("Date (jj/mm/aaaa)")); form.add(champDate);
        form.add(new JLabel()); form.add(new JLabel());
        form.add(bouton("Ajouter", () -> enregistrer(null)));
        form.add(bouton("Modifier", this::modifier));
        form.add(bouton("Supprimer", this::supprimer));
        form.add(bouton("Vider", this::rafraichir));

        add(form, BorderLayout.NORTH);
        add(Theme.avecRecherche(table), BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(e -> choisir());
        rafraichir();
    }

    private JButton bouton(String texte, Runnable action) {
        JButton b = new JButton(texte);
        b.addActionListener(e -> action.run());
        return b;
    }

    private void rafraichir() {
        listeMatieres.removeAllItems();
        for (Matiere m : Depot.get().matieres) listeMatieres.addItem(m);
        modele.setRowCount(0);
        for (Evaluation ev : Depot.get().evaluations) {
            modele.addRow(new Object[]{ev.getId(), ev.getType(), ev.getIntitule(),
                    ev.getDate().format(FORMAT), ev.getPeriode(), ev.getCodeMatiere(), ev.getCoefficient()});
        }
        champIntitule.setText("");
        champDate.setText("");
    }

    private Evaluation selection() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) return null;
        String id = (String) table.getValueAt(ligne, 0);
        for (Evaluation ev : Depot.get().evaluations) {
            if (ev.getId().equals(id)) return ev;
        }
        return null;
    }

    private void choisir() {
        Evaluation ev = selection();
        if (ev == null) return;
        listeMatieres.setSelectedItem(Calculs.trouverMatiere(ev.getCodeMatiere()));
        listeTypes.setSelectedItem(ev.getType());
        listePeriodes.setSelectedItem(ev.getPeriode());
        champIntitule.setText(ev.getIntitule());
        champDate.setText(ev.getDate().format(FORMAT));
    }

    private void modifier() {
        Evaluation ancienne = selection();
        if (ancienne == null) { alerte("Sélectionnez une évaluation."); return; }
        enregistrer(ancienne);
    }

    /** ancienne = null : ajout ; sinon : modification. */
    private void enregistrer(Evaluation ancienne) {
        Matiere matiere = (Matiere) listeMatieres.getSelectedItem();
        String intitule = champIntitule.getText().trim();
        if (matiere == null || intitule.isEmpty()) {
            alerte("La matière et l'intitulé sont obligatoires.");
            return;
        }
        LocalDate date;
        try {
            date = LocalDate.parse(champDate.getText().trim(), FORMAT);
        } catch (DateTimeParseException ex) {
            alerte("Date invalide. Format attendu : jj/mm/aaaa.");
            return;
        }
        if (ancienne != null && !ancienne.getCodeMatiere().equals(matiere.getCode())
                && Depot.get().notes.stream().anyMatch(n -> n.getIdEvaluation().equals(ancienne.getId()))) {
            alerte("Impossible de changer la matière : des notes sont déjà saisies.");
            return;
        }
        Periode periode = (Periode) listePeriodes.getSelectedItem();
        String id = ancienne != null ? ancienne.getId() : "EV" + Depot.get().compteurEvaluation++;
        Evaluation ev = "Examen".equals(listeTypes.getSelectedItem())
                ? new Examen(id, intitule, date, periode, matiere.getCode())
                : new Devoir(id, intitule, date, periode, matiere.getCode());
        if (ancienne == null) {
            Depot.get().evaluations.add(ev);
        } else {
            Depot.get().evaluations.set(Depot.get().evaluations.indexOf(ancienne), ev);
        }
        Depot.sauvegarderOuAlerter(this);
        rafraichir();
    }

    private void supprimer() {
        Evaluation ev = selection();
        if (ev == null) { alerte("Sélectionnez une évaluation."); return; }
        int choix = JOptionPane.showConfirmDialog(this,
                "Supprimer cette évaluation et ses notes ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (choix != JOptionPane.YES_OPTION) return;
        Depot.get().notes.removeIf(n -> n.getIdEvaluation().equals(ev.getId()));
        Depot.get().evaluations.remove(ev);
        Depot.sauvegarderOuAlerter(this);
        rafraichir();
    }

    private void alerte(String message) {
        JOptionPane.showMessageDialog(this, message, "Saisie invalide", JOptionPane.WARNING_MESSAGE);
    }
}