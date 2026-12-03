package fss.notafss.notes.metier;

import fss.notafss.notes.dao.CertificatDAO;
import fss.notafss.notes.dao.CompetenceDAO;
import fss.notafss.notes.dao.OffreDAO;
import fss.notafss.notes.dto.BonusDTO;
import fss.notafss.notes.dto.CritereDTO;
import fss.notafss.notes.dto.OffreDTO;
import fss.notafss.notes.dto.OffreRequest;
import fss.notafss.notes.exception.ApiException;
import fss.notafss.notes.model.Certificat;
import fss.notafss.notes.model.Competence;
import fss.notafss.notes.model.Offre;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OffreMetierTest {

    static class FauxOffreDAO extends OffreDAO {
        final List<Offre> offres = new ArrayList<>();
        long seq = 1;
        @Override public List<Offre> findAll() { return offres; }
        @Override public Offre findById(Long id) { return offres.stream().filter(o -> o.getId().equals(id)).findFirst().orElse(null); }
        @Override public Offre findByReference(String ref) { return offres.stream().filter(o -> o.getReference().equals(ref)).findFirst().orElse(null); }
        @Override public void save(Offre o) { o.setId(seq++); offres.add(o); }
        @Override public Offre update(Offre o) { offres.removeIf(x -> x.getId().equals(o.getId())); offres.add(o); return o; }
        @Override public boolean delete(Long id) { return offres.removeIf(o -> o.getId().equals(id)); }
    }
    static class FauxCompetenceDAO extends CompetenceDAO {
        @Override public Competence findByCode(String code) {
            if (!List.of("JAVA", "XML", "BD", "GL", "ANG").contains(code)) return null;
            Competence c = new Competence(); c.setId((long) code.hashCode()); c.setCode(code); c.setNom(code); c.setTransversale(code.equals("ANG"));
            return c;
        }
    }
    static class FauxCertificatDAO extends CertificatDAO {
        @Override public Certificat findById(Long id) {
            if (id != 1L) return null;
            Certificat c = new Certificat(); c.setId(1L); c.setCode("ORA-JSE17"); c.setNom("Oracle"); c.setOrganisme("Oracle");
            return c;
        }
    }

    final FauxOffreDAO dao = new FauxOffreDAO();
    final OffreMetier m = new OffreMetier(dao, new FauxCompetenceDAO(), new FauxCertificatDAO());

    static OffreRequest requete() {
        OffreRequest r = new OffreRequest();
        r.setReference("OFF-2027-014");
        r.setTitre("Stage d'été : Développeur Java / XML");
        r.setEntreprise("NovaSoft Sfax");
        r.setType("STAGE");
        r.setPlaces(2);
        r.setLangue("Anglais");
        r.setNiveauMin("B1");
        r.setCriteres(new ArrayList<>(List.of(new CritereDTO("JAVA", 35), new CritereDTO("XML", 30),
                new CritereDTO("BD", 15), new CritereDTO("GL", 10), new CritereDTO("ANG", 10))));
        r.setBonus(new ArrayList<>(List.of(new BonusDTO(1L, 5))));
        return r;
    }

    static int statut(Runnable r) {
        return assertThrows(ApiException.class, r::run).getStatus();
    }

    @Test
    void creer_valide() {
        OffreDTO o = m.creer(requete());
        assertNotNull(o.getId());
        assertEquals(5, o.getCriteres().size());
        assertTrue(o.getCriteres().stream().anyMatch(c -> c.getCompetence().equals("ANG") && c.getTransversale()));
        assertEquals("ORA-JSE17", o.getBonus().get(0).getCode());
        assertEquals("B1", o.getNiveauMin());
    }

    @Test
    void sommePoids90_422() {
        OffreRequest r = requete();
        r.getCriteres().remove(4);
        assertEquals(422, statut(() -> m.creer(r)));
    }

    @Test
    void poidsZero_400() {
        OffreRequest r = requete();
        r.getCriteres().set(4, new CritereDTO("ANG", 0));
        assertEquals(400, statut(() -> m.creer(r)));
    }

    @Test
    void competenceEnDouble_400() {
        OffreRequest r = requete();
        r.getCriteres().set(4, new CritereDTO("JAVA", 10));
        assertEquals(400, statut(() -> m.creer(r)));
    }

    @Test
    void competenceInconnue_400() {
        OffreRequest r = requete();
        r.getCriteres().set(4, new CritereDTO("PHP", 10));
        assertEquals(400, statut(() -> m.creer(r)));
    }

    @Test
    void referenceMalFormee_400() {
        OffreRequest r = requete();
        r.setReference("OFFRE-14");
        assertEquals(400, statut(() -> m.creer(r)));
    }

    @Test
    void referenceExistante_409() {
        m.creer(requete());
        assertEquals(409, statut(() -> m.creer(requete())));
    }

    @Test
    void niveauSansLangue_400() {
        OffreRequest r = requete();
        r.setLangue(null);
        assertEquals(400, statut(() -> m.creer(r)));
    }

    @Test
    void bonusHorsBornes_400() {
        OffreRequest r = requete();
        r.setBonus(new ArrayList<>(List.of(new BonusDTO(1L, 12))));
        assertEquals(400, statut(() -> m.creer(r)));
    }

    @Test
    void modifier_remplaceCriteres() {
        Long id = m.creer(requete()).getId();
        OffreRequest r = requete();
        r.setCriteres(new ArrayList<>(List.of(new CritereDTO("JAVA", 60), new CritereDTO("BD", 40))));
        m.modifier(id, r);
        Offre o = dao.findById(id);
        assertEquals(2, o.getCriteres().size());
        assertEquals(List.of("JAVA", "BD"), o.getCriteres().stream().map(c -> c.getCompetence().getCode()).toList());
        assertSame(o, o.getCriteres().get(0).getOffre());
    }

    @Test
    void supprimer_inconnue_404() {
        assertEquals(404, statut(() -> m.supprimer(42L)));
    }

    /** Revue finale : un stage sans critère non transversal ferait échouer « Mon espace » de tous les étudiants. */
    @Test
    void stageToutTransversal_422() {
        OffreRequest r = requete();
        r.setCriteres(new ArrayList<>(List.of(new CritereDTO("ANG", 100))));
        assertEquals(422, statut(() -> m.creer(r)));
    }
}
