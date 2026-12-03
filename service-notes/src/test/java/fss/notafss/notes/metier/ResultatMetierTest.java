package fss.notafss.notes.metier;

import fss.notafss.notes.dao.EtudiantDAO;
import fss.notafss.notes.dao.NoteDAO;
import fss.notafss.notes.dto.ResultatDTO;
import fss.notafss.notes.exception.ApiException;
import fss.notafss.notes.model.Etudiant;
import fss.notafss.notes.model.Matiere;
import fss.notafss.notes.model.Note;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ResultatMetierTest {

    static Etudiant etudiant() {
        Etudiant e = new Etudiant(); e.setId(1L); e.setMatricule("21301003"); e.setNom("Trabelsi"); e.setPrenom("Sarra");
        return e;
    }

    static class FauxEtudiantDAO extends EtudiantDAO {
        @Override public Etudiant findById(Long id) { return id == 1L ? etudiant() : null; }
    }

    static class FauxNoteDAO extends NoteDAO {
        List<Note> notes;
        FauxNoteDAO(List<Note> notes) { this.notes = notes; }
        @Override public List<Note> findByEtudiant(Long etudiantId) { return notes; }
    }

    static Note note(String code, double coef, double valeur) {
        Matiere m = new Matiere(); m.setCode(code); m.setNom(code); m.setCoefficient(coef);
        Note n = new Note(); n.setEtudiant(etudiant()); n.setMatiere(m); n.setValeur(valeur);
        return n;
    }

    @Test
    void calculIndisponible_leve503() {
        CalculGateway enPanne = (e, notes) -> { throw new RuntimeException("Connection refused"); };
        ResultatMetier metier = new ResultatMetier(new FauxEtudiantDAO(),
                new FauxNoteDAO(List.of(note("SOA301", 3, 12))), enPanne);
        ApiException ex = assertThrows(ApiException.class, () -> metier.resultat(1L));
        assertEquals(503, ex.getStatus());
        assertTrue(ex.getMessage().contains("Service Calcul indisponible"));
    }

    @Test
    void sansNotes_leve404() {
        ResultatMetier metier = new ResultatMetier(new FauxEtudiantDAO(), new FauxNoteDAO(List.of()),
                (e, notes) -> new ResultatDTO());
        ApiException ex = assertThrows(ApiException.class, () -> metier.resultat(1L));
        assertEquals(404, ex.getStatus());
        assertTrue(ex.getMessage().contains("Aucune note"));
    }

    @Test
    void etudiantInconnu_leve404() {
        ResultatMetier metier = new ResultatMetier(new FauxEtudiantDAO(), new FauxNoteDAO(List.of()),
                (e, notes) -> new ResultatDTO());
        assertEquals(404, assertThrows(ApiException.class, () -> metier.resultat(7L)).getStatus());
    }

    @Test
    void faultDuServiceCalcul_conserveSonStatut() {
        CalculGateway fault = (e, notes) -> { throw new ApiException(422, "Note invalide"); };
        ResultatMetier metier = new ResultatMetier(new FauxEtudiantDAO(),
                new FauxNoteDAO(List.of(note("SOA301", 3, 12))), fault);
        assertEquals(422, assertThrows(ApiException.class, () -> metier.resultat(1L)).getStatus());
    }

    @Test
    void resultat_ok_delegueAuGateway() {
        CalculGateway ok = (e, notes) -> {
            ResultatDTO r = new ResultatDTO(); r.setMoyenne(12.0); r.setMention("Assez bien"); r.setDecision("Admis");
            return r;
        };
        ResultatDTO r = new ResultatMetier(new FauxEtudiantDAO(),
                new FauxNoteDAO(List.of(note("SOA301", 3, 12))), ok).resultat(1L);
        assertEquals("Assez bien", r.getMention());
    }
}
