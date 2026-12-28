package ist.notes.ui;

import ist.notes.metier.Administrateur;
import ist.notes.metier.Utilisateur;

import javax.swing.*;
import java.awt.*;
import java.util.function.Supplier;

public class MainFrame extends JFrame {
    private final JTabbedPane onglets = new JTabbedPane();

    public MainFrame(Utilisateur utilisateur) {
        super("Gestion des notes - " + utilisateur.getNom());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        if (utilisateur instanceof Administrateur) {
            String[] noms = {"Étudiants", "Classes et matières", "Évaluations",
                    "Relevés et classement", "Statistiques"};
            Supplier<?>[] ecrans = {EtudiantsPanel::new, ClassesMatieresPanel::new,
                    EvaluationsPanel::new, ReleveClassementPanel::new, StatsPanel::new};
            for (int i = 0; i < noms.length; i++) {
                onglets.addTab(noms[i], (JPanel) ecrans[i].get());
            }
            // l'écran est reconstruit à chaque visite pour afficher les données à jour
            onglets.addChangeListener(e -> {
                int i = onglets.getSelectedIndex();
                onglets.setComponentAt(i, (JPanel) ecrans[i].get());
            });
        } else {
            onglets.addTab("Saisie des notes", new NotesPanel(utilisateur));
        }

        JMenuBar barre = new JMenuBar();
        JMenu menu = new JMenu("Fichier");
        JMenuItem deco = new JMenuItem("Se déconnecter");
        deco.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        JMenuItem quitter = new JMenuItem("Quitter");
        quitter.addActionListener(e -> System.exit(0));
        menu.add(deco);
        menu.add(quitter);
        barre.add(menu);
        setJMenuBar(barre);

        JLabel titre = new JLabel("  Institut : gestion des notes");
        titre.setOpaque(true);
        titre.setBackground(Theme.BLEU);
        titre.setForeground(Color.WHITE);
        titre.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titre.setPreferredSize(new Dimension(0, 60));

        add(titre, BorderLayout.NORTH);
        add(onglets, BorderLayout.CENTER);
    }
}