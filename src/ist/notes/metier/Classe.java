package ist.notes.metier;

import java.io.Serializable;

public class Classe implements Serializable {
    private static final long serialVersionUID = 1L;

    private String code;
    private String libelle;

    public Classe(String code, String libelle) {
        this.code = code;
        this.libelle = libelle;
    }

    public String getCode() { return code; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    @Override
    public String toString() { return code + " - " + libelle; }
}