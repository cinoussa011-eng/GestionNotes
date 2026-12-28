package ist.notes.metier;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class Evaluation implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String intitule;
    private LocalDate date;
    private Periode periode;
    private String codeMatiere;

    protected Evaluation(String id, String intitule, LocalDate date,
                         Periode periode, String codeMatiere) {
        this.id = id;
        this.intitule = intitule;
        this.date = date;
        this.periode = periode;
        this.codeMatiere = codeMatiere;
    }

    public abstract double getCoefficient();
    public abstract String getType();

    public String getId() { return id; }
    public String getIntitule() { return intitule; }
    public LocalDate getDate() { return date; }
    public Periode getPeriode() { return periode; }
    public String getCodeMatiere() { return codeMatiere; }

    @Override
    public String toString() { return getType() + " : " + intitule + " (" + periode + ")"; }
}