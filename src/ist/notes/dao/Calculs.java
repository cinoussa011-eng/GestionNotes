package ist.notes.dao;

import ist.notes.metier.*;

import java.util.*;
import java.util.stream.Collectors;

public class Calculs {
    private Calculs() { }

    public static Note trouverNote(String matricule, String idEvaluation) {
        for (Note n : Depot.get().notes) {
            if (n.getMatriculeEtudiant().equals(matricule) && n.getIdEvaluation().equals(idEvaluation)) {
                return n;
            }
        }
        return null;
    }

    // Une seule note par étudiant et par évaluation
    public static void enregistrerNote(String matricule, String idEvaluation, double valeur)
            throws NoteInvalideException {
        Note existante = trouverNote(matricule, idEvaluation);
        if (existante != null) {
            existante.setValeur(valeur);
        } else {
            Depot.get().notes.add(new Note(matricule, idEvaluation, valeur));
        }
    }

    public static Matiere trouverMatiere(String code) {
        for (Matiere m : Depot.get().matieres) {
            if (m.getCode().equals(code)) return m;
        }
        return null;
    }

    public static Classe trouverClasse(String code) {
        for (Classe c : Depot.get().classes) {
            if (c.getCode().equals(code)) return c;
        }
        return null;
    }

    public static Etudiant trouverEtudiant(String matricule) {
        for (Etudiant e : Depot.get().etudiants) {
            if (e.getMatricule().equals(matricule)) return e;
        }
        return null;
    }

    public static double moyenneMatiere(Etudiant e, Matiere m, Periode p) {
        double somme = 0;
        double coeffs = 0;
        for (Evaluation ev : Depot.get().evaluations) {
            if (!ev.getCodeMatiere().equals(m.getCode()) || ev.getPeriode() != p) continue;
            Note n = trouverNote(e.getMatricule(), ev.getId());
            if (n == null) continue;
            somme += n.getValeur() * ev.getCoefficient();
            coeffs += ev.getCoefficient();
        }
        return coeffs == 0 ? Double.NaN : somme / coeffs;
    }

    public static List<Matiere> matieresDeClasse(String codeClasse) {
        List<Matiere> res = new ArrayList<>();
        for (Matiere m : Depot.get().matieres) {
            if (m.getCodeClasse().equals(codeClasse)) res.add(m);
        }
        return res;
    }

    public static Releve construireReleve(Etudiant e, Periode p) {
        Releve r = new Releve(e, p);
        double somme = 0;
        double coeffs = 0;
        for (Matiere m : matieresDeClasse(e.getCodeClasse())) {
            double moy = moyenneMatiere(e, m, p);
            if (Double.isNaN(moy)) continue;
            r.ajouterMoyenne(m, moy);
            somme += moy * m.getCoefficient();
            coeffs += m.getCoefficient();
        }
        r.setMoyenneGenerale(coeffs == 0 ? 0 : somme / coeffs);
        return r;
    }

    public static List<Etudiant> etudiantsDeClasse(String codeClasse) {
        return Depot.get().etudiants.stream()
                .filter(e -> e.getCodeClasse().equals(codeClasse))
                .collect(Collectors.toList());
    }

    public static List<Releve> classement(String codeClasse, Periode p) {
        List<Releve> releves = new ArrayList<>();
        for (Etudiant e : etudiantsDeClasse(codeClasse)) {
            releves.add(construireReleve(e, p));
        }
        releves.sort((a, b) -> Double.compare(b.getMoyenneGenerale(), a.getMoyenneGenerale()));
        int rang = 0;
        for (int i = 0; i < releves.size(); i++) {
            if (i == 0 || releves.get(i).getMoyenneGenerale() != releves.get(i - 1).getMoyenneGenerale()) {
                rang = i + 1;
            }
            releves.get(i).setRang(rang);
        }
        return releves;
    }

    public static double tauxReussite(String codeClasse, Periode p) {
        List<Releve> rel = classement(codeClasse, p);
        if (rel.isEmpty()) return 0;
        long admis = rel.stream().filter(Releve::estAdmis).count();
        return 100.0 * admis / rel.size();
    }

    public static double moyenneClasseMatiere(String codeClasse, Matiere m, Periode p) {
        double somme = 0;
        int nb = 0;
        for (Etudiant e : etudiantsDeClasse(codeClasse)) {
            double moy = moyenneMatiere(e, m, p);
            if (!Double.isNaN(moy)) {
                somme += moy;
                nb++;
            }
        }
        return nb == 0 ? Double.NaN : somme / nb;
    }

    public static Utilisateur authentifier(String login, String mdp) {
        for (Utilisateur u : Depot.get().utilisateurs) {
            if (u.authentifier(login, mdp)) return u;
        }
        return null;
    }
}