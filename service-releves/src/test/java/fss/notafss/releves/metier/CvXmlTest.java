package fss.notafss.releves.metier;

import fss.notafss.releves.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CvXmlTest {

    private String exemple() throws Exception {
        return new String(getClass().getResourceAsStream("/cv_test.xml").readAllBytes(), StandardCharsets.UTF_8);
    }

    private static String requete(String titre) {
        for (String[] q : CvMetier.REQUETES_CV) if (q[0].equals(titre)) return q[1];
        throw new AssertionError("requête absente : " + titre);
    }

    @Test
    void exemple_conforme() throws Exception {
        assertDoesNotThrow(() -> XmlCv.valider(exemple()));
    }

    @Test
    void niveauInvalide_rejete() throws Exception {
        String faux = exemple().replace("niveau=\"B2\"", "niveau=\"D1\"");
        ApiException e = assertThrows(ApiException.class, () -> XmlCv.valider(faux));
        assertTrue(e.getMessage().contains("XSD"));
    }

    @Test
    void pourcentageHorsBornes_rejete() throws Exception {
        String faux = exemple().replace("<pourcentage>80.0</pourcentage>", "<pourcentage>120</pourcentage>");
        assertThrows(ApiException.class, () -> XmlCv.valider(faux));
    }

    @Test
    void competenceEnDouble_rejetee() throws Exception {
        String faux = exemple().replace("code=\"XML\"", "code=\"JAVA\"");
        assertThrows(ApiException.class, () -> XmlCv.valider(faux));
    }

    @Test
    void requetesPredefinies_surExemple() throws Exception {
        Document doc = XmlCv.versDocument(exemple());
        XPathService x = new XPathService();
        assertTrue(CvMetier.REQUETES_CV.length >= 4);
        assertEquals(List.of("JAVA", "XML", "ANG"), x.evaluer(doc, requete("Compétences ≥ 80 %")));
        assertEquals(List.of("B2"), x.evaluer(doc, requete("Niveau d'anglais")));
        assertEquals(List.of("2"), x.evaluer(doc, requete("Nombre de certificats")));
        assertEquals(List.of("Anglais"), x.evaluer(doc, requete("Meilleure compétence")));
        assertEquals(List.of("Génie logiciel"), x.evaluer(doc, requete("Compétences non évaluées")));
    }
}
