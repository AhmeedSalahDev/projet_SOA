package fss.notafss.notes.metier;

import fss.notafss.notes.dao.EtudiantDAO;
import fss.notafss.notes.dao.MatiereDAO;
import fss.notafss.notes.dao.NoteDAO;
import fss.notafss.notes.dto.NoteRequest;
import fss.notafss.notes.exception.ApiException;
import fss.notafss.notes.model.Etudiant;
import fss.notafss.notes.model.Matiere;
import fss.notafss.notes.model.Note;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NoteMetierTest {

    /** Faux DAO en mémoire : aucune base n'est utilisée par ces tests. */
    static class FauxEtudiantDAO extends EtudiantDAO {
        @Override public Etudiant findById(Long id) {
            if (id != 1L) return null;
            Etudiant e = new Etudiant(); e.setId(1L); e.setNom("Trabelsi"); e.setPrenom("Sarra"); return e;
        }
    }
    static class FauxMatiereDAO extends MatiereDAO {
        @Override public Matiere findById(Long id) {
            if (id != 1L) return null;
            Matiere m = new Matiere(); m.setId(1L); m.setCode("SOA301"); m.setNom("SOA"); m.setCoefficient(3); return m;
        }
    }
    static class FauxNoteDAO extends NoteDAO {
        boolean existe; Note sauvee;
        @Override public boolean existe(Long etudiantId, Long matiereId) { return existe; }
        @Override public void save(Note n) { n.setId(10L); sauvee = n; }
    }

    private NoteMetier metier(FauxNoteDAO notes) {
        return new NoteMetier(notes, new FauxEtudiantDAO(), new FauxMatiereDAO());
    }

    @Test
    void horsBornes_leve400() {
        ApiException e = assertThrows(ApiException.class, () -> Validation.note(25.0));
        assertEquals(400, e.getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> metier(new FauxNoteDAO()).creer(new NoteRequest(1L, 1L, -1.0))).getStatus());
    }

    @Test
    void noteManquante_leve400() {
        assertEquals(400, assertThrows(ApiException.class,
                () -> metier(new FauxNoteDAO()).creer(new NoteRequest(1L, 1L, null))).getStatus());
    }

    @Test
    void doublon_leve409() {
        FauxNoteDAO dao = new FauxNoteDAO();
        dao.existe = true;
        ApiException e = assertThrows(ApiException.class, () -> metier(dao).creer(new NoteRequest(1L, 1L, 12.0)));
        assertEquals(409, e.getStatus());
    }

    @Test
    void etudiantInexistant_leve404() {
        assertEquals(404, assertThrows(ApiException.class,
                () -> metier(new FauxNoteDAO()).creer(new NoteRequest(99L, 1L, 12.0))).getStatus());
    }

    @Test
    void creation_ok_renvoieDTO() {
        FauxNoteDAO dao = new FauxNoteDAO();
        var dto = metier(dao).creer(new NoteRequest(1L, 1L, 14.5));
        assertEquals(10L, dto.getId());
        assertEquals("SOA301", dto.getMatiereCode());
        assertEquals(14.5, dto.getValeur());
        assertNotNull(dao.sauvee);
    }
}
