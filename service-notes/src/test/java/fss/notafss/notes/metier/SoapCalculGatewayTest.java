package fss.notafss.notes.metier;

import fss.notafss.client.calcul.proxy.DemandeScore;
import fss.notafss.client.calcul.proxy.DetailCritere;
import fss.notafss.client.calcul.proxy.ResultatScore;
import fss.notafss.notes.dto.CritereScoreDTO;
import fss.notafss.notes.dto.DemandeScoreDTO;
import fss.notafss.notes.dto.ScoreDTO;
import fss.notafss.notes.exception.ApiException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SoapCalculGatewayTest {

    @Test
    void conversionAllerRetour_conserveTousLesChamps() {
        DemandeScoreDTO d = new DemandeScoreDTO();
        d.setTypeOffre("STAGE");
        d.setNiveauRequis("B1");
        d.setNiveauEtudiant("B2");
        d.setCriteres(new ArrayList<>(List.of(new CritereScoreDTO("JAVA", 60, 80.0, false),
                new CritereScoreDTO("GL", 30, null, false), new CritereScoreDTO("ANG", 10, 90.0, true))));
        d.setBonusObtenus(new ArrayList<>(List.of(5.0)));

        DemandeScore p = SoapCalculGateway.versProxy(d);
        assertEquals("STAGE", p.getTypeOffre());
        assertEquals("B1", p.getNiveauRequis());
        assertEquals("B2", p.getNiveauEtudiant());
        assertEquals(3, p.getCritere().size());
        assertEquals("GL", p.getCritere().get(1).getCompetence());
        assertNull(p.getCritere().get(1).getPourcentage());
        assertTrue(p.getCritere().get(2).isTransversale());
        assertEquals(60, p.getCritere().get(0).getPoids());
        assertEquals(List.of(5.0), p.getBonus());

        ResultatScore r = new ResultatScore();
        r.setScore(85.8); r.setBase(80.8); r.setBonus(5); r.setIncomplet(true); r.setElimine(false); r.setMotif(null);
        DetailCritere dc = new DetailCritere();
        dc.setCompetence("ANG"); dc.setPoids(10); dc.setPoidsEffectif(0); dc.setPourcentage(90.0); dc.setContribution(0); dc.setRetire(true);
        r.getDetail().add(dc);

        ScoreDTO s = SoapCalculGateway.depuisProxy(r);
        assertEquals(85.8, s.getScore());
        assertEquals(80.8, s.getBase());
        assertEquals(5.0, s.getBonus());
        assertTrue(s.isIncomplet());
        assertFalse(s.isElimine());
        assertNull(s.getMotif());
        assertEquals(1, s.getDetails().size());
        assertTrue(s.getDetails().get(0).isRetire());
        assertEquals(90.0, s.getDetails().get(0).getPourcentage());
    }

    @Test
    void wsdlInjoignable_leve503() {
        SoapCalculGateway g = new SoapCalculGateway("http://localhost:1/x?wsdl");
        DemandeScoreDTO d = new DemandeScoreDTO();
        d.setTypeOffre("EMPLOI");
        ApiException e = assertThrows(ApiException.class, () -> g.calculerScore(d));
        assertEquals(503, e.getStatus());
        assertTrue(e.getMessage().contains("Service Calcul indisponible"));
    }
}
