package ist.notes.metier;

public class Administrateur extends Utilisateur {
    private static final long serialVersionUID = 1L;

    public Administrateur(String login, String motDePasse, String nom) {
        super(login, motDePasse, nom);
    }
}