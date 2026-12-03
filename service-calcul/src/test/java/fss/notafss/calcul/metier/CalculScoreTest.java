package fss.notafss.calcul.metier;

import fss.notafss.calcul.exception.CriteresInvalidesException;
import fss.notafss.calcul.model.CritereScore;
import fss.notafss.calcul.model.DemandeScore;
import fss.notafss.calcul.model.DetailCritere;
import fss.notafss.calcul.model.ResultatScore;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CalculScoreTest {

    private final CalculScore s = new CalculScore();

    private static CritereScore c(String competence, int poids, Double pct, boolean transversale) {
        return new CritereScore(competence, poids, pct, transversale);
    }

    private static List<CritereScore> criteresReference() {
        return new ArrayList<>(List.of(
                c("JAVA", 35, 80.0, false), c("XML", 30, 85.0, false), c("BD", 15, 75.0, false),
                c("GL", 10, 80.0, false), c("ANG", 10, 90.0, true)));
    }

    /** Demande de référence : stage, Anglais B1 exigé, étudiant B2, bonus Oracle +5. */
    private static DemandeScore demande(String type, String requis, String etudiant,
                                        List<CritereScore> criteres, Double... bonus) {
        return new DemandeScore(type, requis, etudiant, criteres, new ArrayList<>(Arrays.asList(bonus)));
    }

    private static DemandeScore reference() {
        return demande("STAGE", "B1", "B2", criteresReference(), 5.0);
    }

    private static DetailCritere detail(ResultatScore r, String code) {
        return r.getDetails().stream().filter(d -> d.getCompetence().equals(code)).findFirst().orElseThrow();
    }

    @Test
    void stage_retireTransversalEtRenormalise() throws Exception {
        // (35×80 + 30×85 + 15×75 + 10×80) / 90 = 80,83 ; + 5 = 85,83
        ResultatScore r = s.calculerScore(reference());
        assertEquals(80.8, r.getBase());
        assertEquals(5.0, r.getBonus());
        assertEquals(85.8, r.getScore());
        DetailCritere ang = detail(r, "ANG");
        assertTrue(ang.isRetire());
        assertEquals(0.0, ang.getContribution());
        assertEquals(38.9, detail(r, "JAVA").getPoidsEffectif());
        assertFalse(r.isElimine());
        assertFalse(r.isIncomplet());
    }

    @Test
    void emploi_toutCompte() throws Exception {
        // (7275 + 10×90) / 100 = 81,75 ; + 5 = 86,75
        ResultatScore r = s.calculerScore(demande("EMPLOI", "B1", "B2", criteresReference(), 5.0));
        assertEquals(81.8, r.getBase());
        assertEquals(86.8, r.getScore());
        assertFalse(detail(r, "ANG").isRetire());
        assertEquals(10.0, detail(r, "ANG").getPoidsEffectif());
    }

    @Test
    void bonusPlafonneA100() throws Exception {
        List<CritereScore> cr = List.of(c("JAVA", 60, 100.0, false), c("XML", 40, 100.0, false));
        ResultatScore r = s.calculerScore(demande("EMPLOI", null, null, new ArrayList<>(cr), 5.0, 5.0));
        assertEquals(100.0, r.getScore());
        assertEquals(10.0, r.getBonus());
    }

    @Test
    void langueInferieure_elimine() throws Exception {
        ResultatScore r = s.calculerScore(demande("STAGE", "B1", "A2", criteresReference(), 5.0));
        assertTrue(r.isElimine());
        assertEquals(0.0, r.getScore());
        assertEquals("Langue < B1", r.getMotif());
    }

    @Test
    void langueAbsente_elimine() throws Exception {
        assertTrue(s.calculerScore(demande("STAGE", "B1", null, criteresReference())).isElimine());
    }

    @Test
    void langueEgale_nonElimine() throws Exception {
        assertFalse(s.calculerScore(demande("STAGE", "B1", "B1", criteresReference())).isElimine());
    }

    @Test
    void sansExigenceLangue_nonElimine() throws Exception {
        ResultatScore r = s.calculerScore(demande("STAGE", null, null, criteresReference()));
        assertFalse(r.isElimine());
        assertNull(r.getMotif());
    }

    @Test
    void competenceNonEvaluee_incompletEtZero() throws Exception {
        List<CritereScore> cr = criteresReference();
        cr.set(3, c("GL", 10, null, false));
        ResultatScore r = s.calculerScore(demande("STAGE", "B1", "B2", cr));
        assertTrue(r.isIncomplet());
        assertEquals(0.0, detail(r, "GL").getContribution());
        assertNull(detail(r, "GL").getPourcentage());
        assertEquals(71.9, r.getBase()); // 6475 / 90 = 71,94
    }

    @Test
    void sommePoidsDifferenteDe100_fault() {
        List<CritereScore> cr = criteresReference();
        cr.remove(4); // 35 + 30 + 15 + 10 = 90
        assertThrows(CriteresInvalidesException.class, () -> s.calculerScore(demande("STAGE", null, null, cr)));
    }

    @Test
    void poidsHorsBornes_fault() {
        List<CritereScore> cr = List.of(c("JAVA", 100, 80.0, false), c("XML", 0, 80.0, false));
        assertThrows(CriteresInvalidesException.class,
                () -> s.calculerScore(demande("EMPLOI", null, null, new ArrayList<>(cr))));
    }

    @Test
    void pourcentageHorsBornes_fault() {
        List<CritereScore> cr = List.of(c("JAVA", 100, 120.0, false));
        assertThrows(CriteresInvalidesException.class,
                () -> s.calculerScore(demande("EMPLOI", null, null, new ArrayList<>(cr))));
    }

    @Test
    void typeInconnu_fault() {
        assertThrows(CriteresInvalidesException.class,
                () -> s.calculerScore(demande("CDD", null, null, criteresReference())));
    }

    @Test
    void niveauInconnu_fault() {
        assertThrows(CriteresInvalidesException.class,
                () -> s.calculerScore(demande("STAGE", "D1", "B2", criteresReference())));
    }

    @Test
    void criteresVides_fault() {
        assertThrows(CriteresInvalidesException.class,
                () -> s.calculerScore(demande("STAGE", null, null, new ArrayList<>())));
    }

    @Test
    void stageToutTransversal_fault() {
        List<CritereScore> cr = List.of(c("ANG", 100, 90.0, true));
        CriteresInvalidesException e = assertThrows(CriteresInvalidesException.class,
                () -> s.calculerScore(demande("STAGE", null, null, new ArrayList<>(cr))));
        assertTrue(e.getMessage().contains("aucun critère non transversal"));
    }
}
