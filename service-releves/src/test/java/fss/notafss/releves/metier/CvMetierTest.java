package fss.notafss.releves.metier;

import fss.notafss.releves.dto.CertificatNotes;
import fss.notafss.releves.dto.CompetenceNotes;
import fss.notafss.releves.dto.LangueNotes;
import fss.notafss.releves.dto.ProfilNotes;
import fss.notafss.releves.dto.ResultatNotes;
import fss.notafss.releves.exception.ApiException;
import fss.notafss.releves.model.Cv;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CvMetierTest {

    static ProfilNotes profil() {
        ProfilNotes p = new ProfilNotes();
        p.setEtudiantId(1L); p.setMatricule("21301001"); p.setNom("Essafi"); p.setPrenom("Mohamed Yassine");
        p.setCompetences(List.of(new CompetenceNotes("JAVA", "Programmation Java", false, 80.04),
                new CompetenceNotes("GL", "Génie logiciel", false, null)));
        p.setLangues(List.of(new LangueNotes("Anglais", "B2")));
        p.setCertificats(List.of(new CertificatNotes(1L, "ORA-JSE17", "Oracle Java SE 17", "Oracle", 2026)));
        return p;
    }

    static ResultatNotes resultat() {
        ResultatNotes r = new ResultatNotes();
        r.setEtudiantId(1L); r.setMoyenne(15.916); r.setMention("Bien"); r.setDecision("Admis");
        return r;
    }

    @Test
    void construire_copieProfilEtResultat() {
        Cv cv = new CvMetier(id -> resultat(), id -> profil()).construire(1L, LocalDate.of(2026, 12, 2));
        assertEquals("21301001", cv.getEtudiant().getMatricule());
        assertEquals("2026-12-02", cv.getDateEdition());
        assertEquals(15.92, cv.getResultat().getMoyenne());
        assertEquals("Bien", cv.getResultat().getMention());
        assertEquals(80.0, cv.getCompetences().get(0).getPourcentage());
        assertTrue(cv.getCompetences().get(0).isEvaluee());
        assertEquals("B2", cv.getLangues().get(0).getNiveau());
        assertEquals("ORA-JSE17", cv.getCertificats().get(0).getCode());
    }

    @Test
    void competenceNonEvaluee_sansPourcentage() {
        Cv cv = new CvMetier(id -> resultat(), id -> profil()).construire(1L, LocalDate.of(2026, 12, 2));
        assertNull(cv.getCompetences().get(1).getPourcentage());
        assertFalse(cv.getCompetences().get(1).isEvaluee());
    }

    @Test
    void sansNotes_cvSansResultat() {
        Cv cv = new CvMetier(id -> { throw new ApiException(404, "Aucune note"); }, id -> profil())
                .construire(1L, LocalDate.of(2026, 12, 2));
        assertNull(cv.getResultat());
    }

    @Test
    void etudiantInconnu_404Relaye() {
        ApiException e = assertThrows(ApiException.class, () -> new CvMetier(id -> resultat(),
                id -> { throw new ApiException(404, "Étudiant 9 introuvable."); }).construire(9L, LocalDate.now()));
        assertEquals(404, e.getStatus());
    }
}
