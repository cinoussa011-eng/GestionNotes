package ist.notes.metier;

import java.io.Serializable;
import java.time.LocalDate;

public class Etudiant implements Serializable {
    private static final long serialVersionUID = 1L;

    private String matricule;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private String codeClasse;

    public Etudiant(String matricule, String nom, String prenom,
                    LocalDate dateNaissance, String codeClasse) {
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.dateNaissance = dateNaissance;
        this.codeClasse = codeClasse;
    }

    public String getMatricule() { return matricule; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public LocalDate getDateNaissance() { return dateNaissance; }
    public String getCodeClasse() { return codeClasse; }

    @Override
    public String toString() { return matricule + " - " + nom + " " + prenom; }
}