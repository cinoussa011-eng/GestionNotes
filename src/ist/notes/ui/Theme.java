package ist.notes.ui;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.regex.Pattern;

public class Theme {
    public static final Color BLEU = new Color(25, 70, 130);

    public static void appliquer() {
        UIManager.put("control", new Color(244, 246, 250));
        UIManager.put("nimbusBase", BLEU);
        UIManager.put("nimbusBlueGrey", new Color(170, 185, 205));
        UIManager.put("nimbusFocus", new Color(240, 150, 40));
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            System.err.println("Thème indisponible : " + e.getMessage());
        }
        UIManager.getLookAndFeelDefaults().put("defaultFont", new Font("Segoe UI", Font.PLAIN, 15));
        UIManager.getLookAndFeelDefaults().put("Table.rowHeight", 30);
        UIManager.getLookAndFeelDefaults().put("Table.alternateRowColor", new Color(232, 238, 248));
    }

    public static JPanel avecRecherche(JTable table) {
        JTextField champ = new JTextField(20);
        TableRowSorter<TableModel> tri = new TableRowSorter<>(table.getModel());
        table.setRowSorter(tri);
        champ.getDocument().addDocumentListener(new DocumentListener() {
            private void filtrer() {
                tri.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(champ.getText().trim())));
            }
            public void insertUpdate(DocumentEvent e) { filtrer(); }
            public void removeUpdate(DocumentEvent e) { filtrer(); }
            public void changedUpdate(DocumentEvent e) { filtrer(); }
        });
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(new JLabel("Rechercher :"));
        haut.add(champ);
        JPanel panneau = new JPanel(new BorderLayout());
        panneau.add(haut, BorderLayout.NORTH);
        panneau.add(new JScrollPane(table), BorderLayout.CENTER);
        return panneau;
    }
}