package ist.notes.metier;

import java.util.LinkedHashMap;
import java.util.Map;

public class Releve {
    private final Etudiant etudiant;
    private final Periode periode;
    private final Map<Matiere, Double> moyennesMatieres = new LinkedHashMap<>();
    private double moyenneGenerale;
    private int rang;

    public Releve(Etudiant etudiant, Periode periode) {
        this.etudiant = etudiant;
        this.periode = periode;
    }

    public void ajouterMoyenne(Matiere m, double moyenne) { moyennesMatieres.put(m, moyenne); }
    public void setMoyenneGenerale(double moyenneGenerale) { this.moyenneGenerale = moyenneGenerale; }
    public void setRang(int rang) { this.rang = rang; }

    public Etudiant getEtudiant() { return etudiant; }
    public Periode getPeriode() { return periode; }
    public Map<Matiere, Double> getMoyennesMatieres() { return moyennesMatieres; }
    public double getMoyenneGenerale() { return moyenneGenerale; }
    public int getRang() { return rang; }

    public boolean estAdmis() { return moyenneGenerale >= 10.0; }
}