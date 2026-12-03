package fss.notafss.notes.metier;

import fss.notafss.notes.dto.CompetenceDTO;
import fss.notafss.notes.model.Competence;
import fss.notafss.notes.model.Matiere;
import fss.notafss.notes.model.Note;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Profil de compétences : pour chaque compétence, moyenne pondérée (par les coefficients)
 * des notes des matières qui l'alimentent, convertie en pourcentage (note / 20 × 100).
 */
public final class CompetenceMetier {

    private CompetenceMetier() {
    }

    public static List<CompetenceDTO> calculerProfil(List<Competence> competences, List<Note> notes) {
        List<CompetenceDTO> profil = new ArrayList<>();
        for (Competence c : competences) {
            double somme = 0, coefs = 0;
            for (Note n : notes) {
                Competence cn = n.getMatiere().getCompetence();
                if (cn != null && cn.getCode().equals(c.getCode())) {
                    somme += n.getValeur() * n.getMatiere().getCoefficient();
                    coefs += n.getMatiere().getCoefficient();
                }
            }
            CompetenceDTO d = new CompetenceDTO();
            d.setCode(c.getCode());
            d.setNom(c.getNom());
            d.setTransversale(c.isTransversale());
            d.setPourcentage(coefs == 0 ? null : arrondi(somme / coefs * 5));
            for (Matiere m : c.getMatieres()) d.getMatieres().add(m.getCode());
            profil.add(d);
        }
        return profil;
    }

    static double arrondi(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}
