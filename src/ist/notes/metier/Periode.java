package ist.notes.metier;

public enum Periode {
    SEMESTRE_1("Semestre 1"),
    SEMESTRE_2("Semestre 2");

    private final String libelle;

    Periode(String libelle) {
        this.libelle = libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}