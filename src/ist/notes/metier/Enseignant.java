package ist.notes.metier;

public class Enseignant extends Utilisateur {
    private static final long serialVersionUID = 1L;

    public Enseignant(String login, String motDePasse, String nom) {
        super(login, motDePasse, nom);
    }
}