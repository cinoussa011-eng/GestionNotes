package ist.notes.metier;

import java.io.Serializable;

public class Note implements Serializable {
    private static final long serialVersionUID = 1L;

    private String matriculeEtudiant;
    private String idEvaluation;
    private double valeur;

    public Note(String matriculeEtudiant, String idEvaluation, double valeur)
            throws NoteInvalideException {
        this.matriculeEtudiant = matriculeEtudiant;
        this.idEvaluation = idEvaluation;
        setValeur(valeur);
    }

    public String getMatriculeEtudiant() { return matriculeEtudiant; }
    public String getIdEvaluation() { return idEvaluation; }
    public double getValeur() { return valeur; }

    public void setValeur(double valeur) throws NoteInvalideException {
        if (valeur < 0 || valeur > 20) {
            throw new NoteInvalideException("La note doit être comprise entre 0 et 20.");
        }
        this.valeur = valeur;
    }
}