package ist.notes.ui;

import ist.notes.dao.Depot;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Theme.appliquer();
        Depot.get();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}