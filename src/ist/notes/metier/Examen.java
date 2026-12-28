package ist.notes.metier;

import java.time.LocalDate;

public class Examen extends Evaluation {
    private static final long serialVersionUID = 1L;

    public Examen(String id, String intitule, LocalDate date,
                  Periode periode, String codeMatiere) {
        super(id, intitule, date, periode, codeMatiere);
    }

    @Override
    public double getCoefficient() { return 2.0; }

    @Override
    public String getType() { return "Examen"; }
}