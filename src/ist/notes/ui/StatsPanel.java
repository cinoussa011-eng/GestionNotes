package ist.notes.ui;

import ist.notes.dao.Calculs;
import ist.notes.dao.Depot;
import ist.notes.metier.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class StatsPanel extends JPanel {
    private final JComboBox<Classe> listeClasses = new JComboBox<>();
    private final JComboBox<Periode> listePeriodes = new JComboBox<>(Periode.values());
    private final JLabel labelTaux = new JLabel(" ");
    private final JLabel labelEffectif = new JLabel(" ");
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Matière", "Coeff.", "Moyenne de la classe"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(modele);

    public StatsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(new JLabel("Classe")); haut.add(listeClasses);
        haut.add(new JLabel("Période")); haut.add(listePeriodes);
        JButton calculer = new JButton("Calculer");
        calculer.addActionListener(e -> calculer());
        haut.add(calculer);

        JPanel resume = new JPanel(new GridLayout(2, 1));
        resume.setBorder(BorderFactory.createTitledBorder("Synthèse"));
        labelTaux.setFont(labelTaux.getFont().deriveFont(Font.BOLD, 16f));
        resume.add(labelTaux);
        resume.add(labelEffectif);

        JPanel nord = new JPanel(new BorderLayout());
        nord.add(haut, BorderLayout.NORTH);
        nord.add(resume, BorderLayout.CENTER);

        add(nord, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        for (Classe c : Depot.get().classes) listeClasses.addItem(c);
    }

    private void calculer() {
        modele.setRowCount(0);
        Classe c = (Classe) listeClasses.getSelectedItem();
        if (c == null) {
            JOptionPane.showMessageDialog(this, "Aucune classe disponible.", "Statistiques",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        Periode p = (Periode) listePeriodes.getSelectedItem();
        int effectif = Calculs.etudiantsDeClasse(c.getCode()).size();
        labelTaux.setText(String.format("Taux de réussite : %.1f %%", Calculs.tauxReussite(c.getCode(), p)));
        labelEffectif.setText("Effectif de la classe : " + effectif + " étudiant(s)");
        for (Matiere m : Calculs.matieresDeClasse(c.getCode())) {
            double moy = Calculs.moyenneClasseMatiere(c.getCode(), m, p);
            modele.addRow(new Object[]{m.getIntitule(), m.getCoefficient(),
                    Double.isNaN(moy) ? "Aucune note" : String.format("%.2f", moy)});
        }
    }
}