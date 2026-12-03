package fss.notafss.releves.metier;

import fss.notafss.releves.exception.ApiException;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class ReleveXmlTest {

    private String exemple() throws Exception {
        return new String(getClass().getResourceAsStream("/releve_test.xml").readAllBytes(), StandardCharsets.UTF_8);
    }

    @Test
    void accents_valides() throws Exception {
        assertDoesNotThrow(() -> XmlReleve.valider(exemple()));
    }

    @Test
    void noteInvalide_rejetee() throws Exception {
        String faux = exemple().replace("<note>15.0</note>", "<note>25</note>");
        ApiException e = assertThrows(ApiException.class, () -> XmlReleve.valider(faux));
        assertEquals(500, e.getStatus());
        assertTrue(e.getMessage().contains("XSD"));
    }

    @Test
    void codeMatiereInvalide_rejete() throws Exception {
        String faux = exemple().replace("code=\"JEE302\"", "code=\"jee2\"");
        assertThrows(ApiException.class, () -> XmlReleve.valider(faux));
    }

    @Test
    void mentionInconnue_rejetee() throws Exception {
        String faux = exemple().replace("<mention>Assez bien</mention>", "<mention>Excellent</mention>");
        assertThrows(ApiException.class, () -> XmlReleve.valider(faux));
    }
}
