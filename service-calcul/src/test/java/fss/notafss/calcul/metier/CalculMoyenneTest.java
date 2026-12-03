package fss.notafss.calcul.metier;

import fss.notafss.calcul.exception.NotesInvalidesException;
import fss.notafss.calcul.model.LigneNote;
import fss.notafss.calcul.model.ResultatMoyenne;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CalculMoyenneTest {

    private final ICalculMoyenne m = new CalculMoyenne();

    private static LigneNote l(String matiere, double coef, double note) {
        return new LigneNote(matiere, coef, note);
    }

    @Test
    void moyennePonderee() throws Exception {
        // 12×3 + 15×3 + 16×2 = 113 / 8 = 14,125 → arrondi 14,13
        ResultatMoyenne r = m.calculerMoyenne(List.of(l("SOA", 3, 12), l("JEE", 3, 15), l("BDA", 2, 16)));
        assertEquals(14.13, r.getMoyenne());
        assertEquals(8.0, r.getTotalCoefficients());
        assertEquals(3, r.getNombreMatieres());
    }

    @Test
    void mentionEtDecision() throws Exception {
        ResultatMoyenne r = m.calculerMoyenne(List.of(l("SOA", 3, 12), l("JEE", 3, 15), l("BDA", 2, 16)));
        assertEquals("Bien", r.getMention());
        assertEquals("Admis", r.getDecision());
    }

    @Test
    void rattrapage() throws Exception {
        ResultatMoyenne r = m.calculerMoyenne(List.of(l("SOA", 1, 8)));
        assertEquals("Rattrapage", r.getDecision());
        assertEquals("Ajourné", r.getMention());
    }

    @Test
    void bornesMentions() {
        assertEquals("Ajourné", m.determinerMention(9.99));
        assertEquals("Passable", m.determinerMention(10));
        assertEquals("Assez bien", m.determinerMention(12));
        assertEquals("Bien", m.determinerMention(14));
        assertEquals("Très bien", m.determinerMention(16));
    }

    @Test
    void listeVide_fault() {
        assertThrows(NotesInvalidesException.class, () -> m.calculerMoyenne(List.of()));
    }

    @Test
    void listeNulle_fault() {
        assertThrows(NotesInvalidesException.class, () -> m.calculerMoyenne(null));
    }

    @Test
    void noteHorsBornes_fault() {
        NotesInvalidesException e = assertThrows(NotesInvalidesException.class,
                () -> m.calculerMoyenne(List.of(l("SOA", 2, 21))));
        assertTrue(e.getMessage().contains("SOA"), "le message doit citer la matière");
    }

    @Test
    void coefficientNul_fault() {
        assertThrows(NotesInvalidesException.class, () -> m.calculerMoyenne(List.of(l("SOA", 0, 12))));
    }
}
