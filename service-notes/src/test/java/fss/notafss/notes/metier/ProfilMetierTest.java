package fss.notafss.notes.metier;

import fss.notafss.notes.dao.CertificatDAO;
import fss.notafss.notes.dao.CertificatEtudiantDAO;
import fss.notafss.notes.dao.CompetenceDAO;
import fss.notafss.notes.dao.EtudiantDAO;
import fss.notafss.notes.dao.LangueDAO;
import fss.notafss.notes.dao.NoteDAO;
import fss.notafss.notes.dto.CertificatRequest;
import fss.notafss.notes.dto.LangueRequest;
import fss.notafss.notes.exception.ApiException;
import fss.notafss.notes.model.Certificat;
import fss.notafss.notes.model.CertificatEtudiant;
import fss.notafss.notes.model.Competence;
import fss.notafss.notes.model.Etudiant;
import fss.notafss.notes.model.LangueEtudiant;
import fss.notafss.notes.model.Note;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProfilMetierTest {

    static Etudiant etudiant() {
        Etudiant e = new Etudiant(); e.setId(1L); e.setMatricule("21301001"); e.setNom("Essafi"); e.setPrenom("Mohamed Yassine");
        return e;
    }

    static class FauxEtudiantDAO extends EtudiantDAO {
        @Override public Etudiant findById(Long id) { return id == 1L ? etudiant() : null; }
    }
    static class FauxNoteDAO extends NoteDAO {
        @Override public List<Note> findByEtudiant(Long id) { return List.of(); }
    }
    static class FauxCompetenceDAO extends CompetenceDAO {
        @Override public List<Competence> findAll() { return List.of(); }
    }
    static class FauxLangueDAO extends LangueDAO {
        final List<LangueEtudiant> langues = new ArrayList<>();
        FauxLangueDAO() { LangueEtudiant l = new LangueEtudiant(); l.setEtudiant(etudiant()); l.setLangue("Anglais"); l.setNiveau("B2"); langues.add(l); }
        @Override public List<LangueEtudiant> findByEtudiant(Long id) { return langues; }
        @Override public void save(LangueEtudiant l) { langues.add(l); }
        @Override public boolean delete(Long etudiantId, String langue) { return langues.removeIf(l -> Validation.memeLangue(l.getLangue(), langue)); }
    }
    static class FauxCertificatDAO extends CertificatDAO {
        @Override public Certificat findById(Long id) {
            if (id != 1L) return null;
            Certificat c = new Certificat(); c.setId(1L); c.setCode("ORA-JSE17"); c.setNom("Oracle Java SE 17"); c.setOrganisme("Oracle");
            return c;
        }
        @Override public List<Certificat> findAll() { return List.of(findById(1L)); }
    }
    static class FauxCertificatEtudiantDAO extends CertificatEtudiantDAO {
        final List<CertificatEtudiant> liste = new ArrayList<>();
        @Override public List<CertificatEtudiant> findByEtudiant(Long id) { return liste; }
        @Override public void save(CertificatEtudiant c) { liste.add(c); }
        @Override public boolean delete(Long etudiantId, Long certificatId) { return liste.removeIf(c -> c.getCertificat().getId().equals(certificatId)); }
    }

    final FauxCertificatEtudiantDAO certEtu = new FauxCertificatEtudiantDAO();
    final ProfilMetier m = new ProfilMetier(new FauxEtudiantDAO(), new FauxNoteDAO(), new FauxCompetenceDAO(),
            new FauxLangueDAO(), new FauxCertificatDAO(), certEtu);

    @Test
    void profil_etudiantInconnu_404() {
        assertEquals(404, assertThrows(ApiException.class, () -> m.profil(9L)).getStatus());
    }

    @Test
    void profil_contientLanguesEtCertificats() {
        m.ajouterCertificat(1L, new CertificatRequest(1L, 2026));
        var p = m.profil(1L);
        assertEquals("21301001", p.getMatricule());
        assertEquals("B2", p.getLangues().get(0).getNiveau());
        assertEquals("ORA-JSE17", p.getCertificats().get(0).getCode());
        assertEquals(Integer.valueOf(2026), p.getCertificats().get(0).getAnnee());
    }

    @Test
    void ajouterLangue_doublonCasseDifferente_409() {
        assertEquals(409, assertThrows(ApiException.class,
                () -> m.ajouterLangue(1L, new LangueRequest(" anglais ", "C1"))).getStatus());
    }

    @Test
    void ajouterLangue_niveauInvalide_400() {
        assertEquals(400, assertThrows(ApiException.class,
                () -> m.ajouterLangue(1L, new LangueRequest("Espagnol", "B3"))).getStatus());
    }

    @Test
    void ajouterLangue_valide() {
        var l = m.ajouterLangue(1L, new LangueRequest("Espagnol", "a2"));
        assertEquals("Espagnol", l.getLangue());
        assertEquals("A2", l.getNiveau());
    }

    @Test
    void ajouterCertificat_inconnu_404() {
        assertEquals(404, assertThrows(ApiException.class,
                () -> m.ajouterCertificat(1L, new CertificatRequest(7L, 2025))).getStatus());
    }

    @Test
    void ajouterCertificat_doublon_409() {
        m.ajouterCertificat(1L, new CertificatRequest(1L, 2025));
        assertEquals(409, assertThrows(ApiException.class,
                () -> m.ajouterCertificat(1L, new CertificatRequest(1L, 2026))).getStatus());
    }

    @Test
    void ajouterCertificat_anneeHorsBornes_400() {
        assertEquals(400, assertThrows(ApiException.class,
                () -> m.ajouterCertificat(1L, new CertificatRequest(1L, 1990))).getStatus());
    }

    @Test
    void supprimerLangue_absente_404() {
        assertEquals(404, assertThrows(ApiException.class, () -> m.supprimerLangue(1L, "Japonais")).getStatus());
    }
}
