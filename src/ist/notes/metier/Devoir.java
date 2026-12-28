package ist.notes.metier;

import java.time.LocalDate;

public class Devoir extends Evaluation {
    private static final long serialVersionUID = 1L;

    public Devoir(String id, String intitule, LocalDate date,
                  Periode periode, String codeMatiere) {
        super(id, intitule, date, periode, codeMatiere);
    }

    @Override
    public double getCoefficient() { return 1.0; }

    @Override
    public String getType() { return "Devoir"; }
}