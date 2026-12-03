package fss.notafss.calcul.metier;

import fss.notafss.calcul.exception.NotesInvalidesException;
import fss.notafss.calcul.model.LigneNote;
import fss.notafss.calcul.model.ResultatMoyenne;

import java.util.List;

/**
 * Logique métier : moyenne pondérée par les coefficients, mention et décision.
 * Réutilisable hors du service web (tests, autre service...).
 */
public class CalculMoyenne implements ICalculMoyenne {

    public static final double NOTE_MIN = 0, NOTE_MAX = 20;
    public static final double SEUIL_ADMISSION = 10;

    @Override
    public ResultatMoyenne calculerMoyenne(List<LigneNote> lignes) throws NotesInvalidesException {
        if (lignes == null || lignes.isEmpty()) {
            throw new NotesInvalidesException("Aucune note à calculer : la liste des lignes est vide.");
        }
        double somme = 0, totalCoef = 0;
        for (LigneNote l : lignes) {
            String matiere = l.getMatiere() == null ? "?" : l.getMatiere();
            if (l.getNote() < NOTE_MIN || l.getNote() > NOTE_MAX) {
                throw new NotesInvalidesException("Note invalide en " + matiere + " : " + l.getNote()
                        + " (attendu entre 0 et 20).");
            }
            if (l.getCoefficient() <= 0) {
                throw new NotesInvalidesException("Coefficient invalide en " + matiere + " : "
                        + l.getCoefficient() + " (attendu > 0).");
            }
            somme += l.getNote() * l.getCoefficient();
            totalCoef += l.getCoefficient();
        }
        double moyenne = Math.round(somme / totalCoef * 100.0) / 100.0;
        String decision = moyenne >= SEUIL_ADMISSION ? "Admis" : "Rattrapage";
        return new ResultatMoyenne(moyenne, determinerMention(moyenne), decision, totalCoef, lignes.size());
    }

    @Override
    public String determinerMention(double moyenne) {
        if (moyenne >= 16) return "Très bien";
        if (moyenne >= 14) return "Bien";
        if (moyenne >= 12) return "Assez bien";
        if (moyenne >= 10) return "Passable";
        return "Ajourné";
    }
}
