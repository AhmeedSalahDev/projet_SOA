package fss.notafss.releves.metier;

import fss.notafss.releves.dto.LigneNotes;
import fss.notafss.releves.dto.ResultatNotes;
import fss.notafss.releves.exception.ApiException;
import fss.notafss.releves.model.Releve;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReleveMetierTest {

    static ResultatNotes resultat() {
        ResultatNotes r = new ResultatNotes();
        r.setEtudiantId(3L); r.setMatricule("21301003"); r.setNom("Trabelsi"); r.setPrenom("Sarra");
        r.setMoyenne(12.13); r.setMention("Assez bien"); r.setDecision("Admis");
        r.setLignes(List.of(new LigneNotes("SOA301", "Architecture SOA et services web", 3, 12),
                            new LigneNotes("RES304", "Réseaux", 2, 8)));
        return r;
    }

    @Test
    void construit_le_releve_depuis_le_service_Notes() {
        ReleveMetier metier = new ReleveMetier(id -> resultat());
        Releve rel = metier.construire(3L, LocalDate.of(2026, 11, 29));
        assertEquals("21301003", rel.getEtudiant().getMatricule());
        assertEquals("2026-2027", rel.getAnneeUniversitaire());
        assertEquals("2026-11-29", rel.getDateEdition());
        assertEquals(2, rel.getMatieres().size());
        assertEquals("Validée", rel.getMatieres().get(0).getStatut());
        assertEquals("Non validée", rel.getMatieres().get(1).getStatut());
        assertEquals(5.0, rel.getResultat().getTotalCoefficients());
    }

    @Test
    void notesArrondiesA2Decimales_pourLeXSD() {
        ResultatNotes r = resultat();
        r.setLignes(List.of(new LigneNotes("SOA301", "SOA", 3, 14.333)));
        Releve rel = new ReleveMetier(id -> r).construire(3L, LocalDate.of(2026, 11, 29));
        assertEquals(14.33, rel.getMatieres().get(0).getNote());
    }

    @Test
    void anneeUniversitaire_commenceEnSeptembre() {
        assertEquals("2025-2026", ReleveMetier.anneeUniversitaire(LocalDate.of(2026, 6, 15)));
        assertEquals("2026-2027", ReleveMetier.anneeUniversitaire(LocalDate.of(2026, 9, 1)));
    }

    @Test
    void erreurDuServiceNotes_estPropagee() {
        ReleveMetier metier = new ReleveMetier(id -> { throw new ApiException(404, "Étudiant 9 introuvable."); });
        assertEquals(404, assertThrows(ApiException.class, () -> metier.construire(9L, LocalDate.now())).getStatus());
    }
}
