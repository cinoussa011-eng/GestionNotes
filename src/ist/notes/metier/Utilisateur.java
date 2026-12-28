package ist.notes.metier;

import java.io.Serializable;

public abstract class Utilisateur implements Serializable {
    private static final long serialVersionUID = 1L;

    private String login;
    private String motDePasse;
    private String nom;

    protected Utilisateur(String login, String motDePasse, String nom) {
        this.login = login;
        this.motDePasse = motDePasse;
        this.nom = nom;
    }

    public boolean authentifier(String login, String mdp) {
        return this.login.equals(login) && this.motDePasse.equals(mdp);
    }

    public String getLogin() { return login; }
    public String getNom() { return nom; }

    @Override
    public String toString() { return nom; }
}