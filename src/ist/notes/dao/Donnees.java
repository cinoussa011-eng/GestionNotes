package ist.notes.dao;

import ist.notes.metier.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Donnees implements Serializable {
    private static final long serialVersionUID = 1L;

    public List<Utilisateur> utilisateurs = new ArrayList<>();
    public List<Etudiant> etudiants = new ArrayList<>();
    public List<Classe> classes = new ArrayList<>();
    public List<Matiere> matieres = new ArrayList<>();
    public List<Evaluation> evaluations = new ArrayList<>();
    public List<Note> notes = new ArrayList<>();
    public int compteurEvaluation = 1;
}