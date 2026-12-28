package ist.notes.ui;

import ist.notes.dao.Calculs;
import ist.notes.metier.Utilisateur;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField champLogin = new JTextField(15);
    private final JPasswordField champMdp = new JPasswordField(15);

    public LoginFrame() {
        super("Gestion des notes - Connexion");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0;
        form.add(new JLabel("Identifiant :"), c);
        c.gridx = 1;
        form.add(champLogin, c);
        c.gridx = 0; c.gridy = 1;
        form.add(new JLabel("Mot de passe :"), c);
        c.gridx = 1;
        form.add(champMdp, c);

        JButton bouton = new JButton("Se connecter");
        bouton.addActionListener(e -> connecter());
        getRootPane().setDefaultButton(bouton);
        c.gridx = 1; c.gridy = 2;
        form.add(bouton, c);

        add(form);
        pack();
        setLocationRelativeTo(null);
    }

    private void connecter() {
        String login = champLogin.getText().trim();
        String mdp = new String(champMdp.getPassword());
        if (login.isEmpty() || mdp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez saisir l'identifiant et le mot de passe.",
                    "Champs obligatoires", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Utilisateur u = Calculs.authentifier(login, mdp);
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Identifiant ou mot de passe incorrect.",
                    "Connexion refusée", JOptionPane.ERROR_MESSAGE);
            champMdp.setText("");
            return;
        }
        new MainFrame(u).setVisible(true);
        dispose();
    }
}