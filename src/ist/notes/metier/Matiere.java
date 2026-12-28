package ist.notes.metier;

import java.io.Serializable;

public class Matiere implements Serializable {
    private static final long serialVersionUID = 1L;

    private String code;
    private String intitule;
    private double coefficient;
    private String codeClasse;
    private String loginEnseignant;

    public Matiere(String code, String intitule, double coefficient,
                   String codeClasse, String loginEnseignant) {
        this.code = code;
        this.intitule = intitule;
        this.coefficient = coefficient;
        this.codeClasse = codeClasse;
        this.loginEnseignant = loginEnseignant;
    }

    public String getCode() { return code; }
    public String getIntitule() { return intitule; }
    public double getCoefficient() { return coefficient; }
    public String getCodeClasse() { return codeClasse; }
    public String getLoginEnseignant() { return loginEnseignant; }

    @Override
    public String toString() { return code + " - " + intitule; }
}