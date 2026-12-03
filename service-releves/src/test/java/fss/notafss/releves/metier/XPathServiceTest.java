package fss.notafss.releves.metier;

import fss.notafss.releves.exception.ApiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class XPathServiceTest {

    private Document doc;
    private final XPathService xpath = new XPathService();

    @BeforeEach
    void charger() throws Exception {
        String xml = new String(getClass().getResourceAsStream("/releve_test.xml").readAllBytes(), StandardCharsets.UTF_8);
        doc = XmlReleve.versDocument(xml);
    }

    @Test
    void matieresValidees() {
        assertEquals(List.of("SOA301", "JEE302"), xpath.evaluer(doc, "//matiere[note>=10]/@code"));
    }

    @Test
    void fonctionCount() {
        assertEquals(List.of("3"), xpath.evaluer(doc, "count(//matiere)"));
    }

    @Test
    void textesAvecAccents() {
        assertEquals(List.of("Réseaux"), xpath.evaluer(doc, "//matiere[statut='Non validée']/nom"));
    }

    @Test
    void expressionInvalide() {
        ApiException e = assertThrows(ApiException.class, () -> xpath.evaluer(doc, "//matiere["));
        assertEquals(400, e.getStatus());
    }

    @Test
    void expressionVide() {
        assertEquals(400, assertThrows(ApiException.class, () -> xpath.evaluer(doc, " ")).getStatus());
    }
}
