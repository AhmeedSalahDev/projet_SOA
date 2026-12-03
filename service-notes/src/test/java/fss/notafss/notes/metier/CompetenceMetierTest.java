package fss.notafss.notes.metier;

import fss.notafss.notes.dto.CompetenceDTO;
import fss.notafss.notes.model.Competence;
import fss.notafss.notes.model.Matiere;
import fss.notafss.notes.model.Note;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CompetenceMetierTest {

    static Competence competence(String code, boolean transversale) {
        Competence c = new Competence();
        c.setCode(code); c.setNom("Compétence " + code); c.setTransversale(transversale);
        c.setMatieres(new ArrayList<>());
        return c;
    }

    static Matiere matiere(String code, double coef, Competence c) {
        Matiere m = new Matiere();
        m.setCode(code); m.setNom(code); m.setCoefficient(coef); m.setCompetence(c);
        if (c != null) c.getMatieres().add(m);
        return m;
    }

    static Note note(Matiere m, double valeur) {
        Note n = new Note(); n.setMatiere(m); n.setValeur(valeur);
        return n;
    }

    static CompetenceDTO dto(List<CompetenceDTO> l, String code) {
        return l.stream().filter(d -> d.getCode().equals(code)).findFirst().orElseThrow();
    }

    @Test
    void uneMatiere_pourcentage() {
        Competence java = competence("JAVA", false);
        Matiere jee = matiere("JEE302", 3, java);
        List<CompetenceDTO> p = CompetenceMetier.calculerProfil(List.of(java), List.of(note(jee, 16)));
        assertEquals(80.0, dto(p, "JAVA").getPourcentage());
        assertEquals(List.of("JEE302"), dto(p, "JAVA").getMatieres());
    }

    @Test
    void deuxMatieres_ponderees() {
        Competence java = competence("JAVA", false);
        Matiere a = matiere("JEE302", 3, java), b = matiere("POO201", 1, java);
        // (3×12 + 1×16) / 4 = 13 → 65 %
        List<CompetenceDTO> p = CompetenceMetier.calculerProfil(List.of(java), List.of(note(a, 12), note(b, 16)));
        assertEquals(65.0, dto(p, "JAVA").getPourcentage());
    }

    @Test
    void sansNote_nonEvaluee() {
        Competence gl = competence("GL", false);
        matiere("GLO306", 2, gl);
        List<CompetenceDTO> p = CompetenceMetier.calculerProfil(List.of(gl), List.of());
        assertNull(dto(p, "GL").getPourcentage());
        assertEquals(1, p.size());
    }

    @Test
    void arrondiUneDecimale() {
        Competence bd = competence("BD", false);
        Matiere m = matiere("BDA303", 2, bd);
        // 15,33 / 20 × 100 = 76,65 → 76,7
        assertEquals(76.7, dto(CompetenceMetier.calculerProfil(List.of(bd), List.of(note(m, 15.33))), "BD").getPourcentage());
    }

    @Test
    void matiereSansCompetence_ignoree() {
        Competence java = competence("JAVA", false);
        Matiere jee = matiere("JEE302", 3, java);
        Matiere libre = matiere("SPO101", 1, null);
        List<CompetenceDTO> p = CompetenceMetier.calculerProfil(List.of(java), List.of(note(jee, 16), note(libre, 2)));
        assertEquals(80.0, dto(p, "JAVA").getPourcentage());
        assertEquals(1, p.size());
    }
}
