package fss.notafss.calcul.metier;

import fss.notafss.calcul.exception.CriteresInvalidesException;
import fss.notafss.calcul.model.CritereScore;
import fss.notafss.calcul.model.DemandeScore;
import fss.notafss.calcul.model.DetailCritere;
import fss.notafss.calcul.model.ResultatScore;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Calcul officiel du score d'un étudiant pour une offre de stage ou d'emploi.
 * Étapes : 1. validation  2. seuil de langue  3. règle stage/emploi  4. score de base  5. bonus (plafond 100).
 */
public class CalculScore {

    public static final List<String> NIVEAUX = List.of("A1", "A2", "B1", "B2", "C1", "C2");

    /** Rang d'un niveau CECRL : A1 = 1 … C2 = 6 ; 0 si absent ; -1 si inconnu. */
    public static int rangNiveau(String niveau) {
        if (niveau == null || niveau.isBlank()) return 0;
        int i = NIVEAUX.indexOf(niveau.trim().toUpperCase());
        return i < 0 ? -1 : i + 1;
    }

    public ResultatScore calculerScore(DemandeScore d) throws CriteresInvalidesException {
        // 1. Validation des critères
        if (d == null) throw new CriteresInvalidesException("Demande absente");
        String type = d.getTypeOffre() == null ? "" : d.getTypeOffre().trim().toUpperCase();
        if (!type.equals("STAGE") && !type.equals("EMPLOI"))
            throw new CriteresInvalidesException("Type d'offre inconnu : " + d.getTypeOffre() + " (STAGE ou EMPLOI)");
        if (rangNiveau(d.getNiveauRequis()) < 0 || rangNiveau(d.getNiveauEtudiant()) < 0)
            throw new CriteresInvalidesException("Niveau de langue inconnu (A1, A2, B1, B2, C1 ou C2)");
        List<CritereScore> criteres = d.getCriteres();
        if (criteres == null || criteres.isEmpty())
            throw new CriteresInvalidesException("L'offre n'a aucun critère");
        int somme = 0;
        Set<String> vus = new HashSet<>();
        for (CritereScore c : criteres) {
            if (c.getCompetence() == null || c.getCompetence().isBlank())
                throw new CriteresInvalidesException("Critère sans compétence");
            if (!vus.add(c.getCompetence()))
                throw new CriteresInvalidesException("Compétence en double : " + c.getCompetence());
            if (c.getPoids() < 1 || c.getPoids() > 100)
                throw new CriteresInvalidesException("Poids hors bornes [1, 100] pour " + c.getCompetence());
            if (c.getPourcentage() != null && (c.getPourcentage() < 0 || c.getPourcentage() > 100))
                throw new CriteresInvalidesException("Pourcentage hors bornes [0, 100] pour " + c.getCompetence());
            somme += c.getPoids();
        }
        if (somme != 100)
            throw new CriteresInvalidesException("La somme des poids doit valoir 100 (actuellement " + somme + ")");
        double bonus = 0;
        if (d.getBonusObtenus() != null) {
            for (Double b : d.getBonusObtenus()) {
                if (b == null || b < 0 || b > 10)
                    throw new CriteresInvalidesException("Bonus de certificat hors bornes [0, 10]");
                bonus += b;
            }
        }

        // 3. Règle de type : pour un stage, les compétences transversales ne comptent pas
        boolean stage = type.equals("STAGE");
        int sommeRetenue = 0;
        for (CritereScore c : criteres) {
            if (!(stage && c.isTransversale())) sommeRetenue += c.getPoids();
        }
        if (sommeRetenue == 0)
            throw new CriteresInvalidesException("Stage : aucun critère non transversal à évaluer");

        // 4. Score de base (pondération ramenée à 100)
        ResultatScore r = new ResultatScore();
        double base = 0;
        for (CritereScore c : criteres) {
            boolean retire = stage && c.isTransversale();
            double poidsEffectif = retire ? 0 : c.getPoids() * 100.0 / sommeRetenue;
            double pct = c.getPourcentage() == null ? 0 : c.getPourcentage();
            if (c.getPourcentage() == null && !retire) r.setIncomplet(true);
            double contribution = poidsEffectif * pct / 100.0;
            base += contribution;
            r.getDetails().add(new DetailCritere(c.getCompetence(), c.getPoids(), arrondi(poidsEffectif),
                    c.getPourcentage(), arrondi(contribution), retire));
        }

        // 2. Seuil de langue (éliminatoire) : vérifié après le détail pour que l'IHM puisse l'afficher
        int requis = rangNiveau(d.getNiveauRequis());
        if (requis > 0 && rangNiveau(d.getNiveauEtudiant()) < requis) {
            r.setElimine(true);
            r.setMotif("Langue < " + d.getNiveauRequis().trim().toUpperCase());
            r.setBase(0);
            r.setBonus(0);
            r.setScore(0);
            return r;
        }

        // 5. Bonus des certificats, score plafonné à 100
        r.setBase(arrondi(base));
        r.setBonus(arrondi(bonus));
        r.setScore(arrondi(Math.min(100, base + bonus)));
        return r;
    }

    static double arrondi(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}
