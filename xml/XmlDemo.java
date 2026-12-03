import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.SchemaFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.File;
import java.io.StringReader;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Démonstration JAXP des livrables XML de NotaFSS (à lancer depuis le dossier xml/) :
 *     java XmlDemo.java
 * 1. valide plan_etudes.xml et releve_exemple.xml avec leurs XSD ;
 * 2. montre qu'un document faux est rejeté ;
 * 3. exécute les requêtes XPath de requetes_xpath.md et vérifie leurs résultats.
 */
public class XmlDemo {

    static int erreurs = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("=== 1. Validation XSD ===");
        valider("plan_etudes.xml", "plan_etudes.xsd");
        valider("releve_exemple.xml", "releve.xsd");
        valider("cv_exemple.xml", "cv.xsd");

        System.out.println("\n=== 2. Documents volontairement faux (doivent être rejetés) ===");
        String releve = Files.readString(new File("releve_exemple.xml").toPath());
        rejeter("note 25 (> 20)", releve.replace("<note>17.0</note>", "<note>25</note>"), "releve.xsd");
        rejeter("mention inconnue", releve.replace("<mention>Bien</mention>", "<mention>Excellent</mention>"), "releve.xsd");
        String plan = Files.readString(new File("plan_etudes.xml").toPath());
        rejeter("enseignant inexistant (keyref)", plan.replace("enseignant=\"E02\"", "enseignant=\"E99\""), "plan_etudes.xsd");
        rejeter("code matière en double (key)", plan.replace("code=\"JEE302\"", "code=\"SOA301\""), "plan_etudes.xsd");
        String cv = Files.readString(new File("cv_exemple.xml").toPath());
        rejeter("CV : niveau de langue D1 (hors CECRL)", cv.replace("niveau=\"B2\"", "niveau=\"D1\""), "cv.xsd");
        rejeter("CV : compétence à 120 %", cv.replace("<pourcentage>80.0</pourcentage>", "<pourcentage>120</pourcentage>"), "cv.xsd");

        System.out.println("\n=== 3. Requêtes XPath ===");
        Document p = charger("plan_etudes.xml");
        Document r = charger("releve_exemple.xml");
        q(p, "Q1  Intitulés des matières du semestre 5", "/planEtudes/semestres/semestre[@numero='5']/matiere/nom",
                List.of("Architecture SOA et services web", "Java EE", "Bases de données avancées"));
        q(p, "Q2  Codes des matières de coefficient ≥ 3", "//matiere[@coefficient >= 3]/@code", List.of("SOA301", "JEE302"));
        q(p, "Q3  Total des crédits de la formation", "sum(//matiere/@credits)", List.of("30"));
        q(p, "Q4  Nombre de matières", "count(//matiere)", List.of("6"));
        q(p, "Q5  Matières enseignées par Ben Ali (jointure par clé)",
                "//matiere[@enseignant = //enseignant[nom='Ben Ali']/@id]/@code", List.of("SOA301", "GLO306"));
        q(p, "Q6  Volume de TP de la matière SOA301", "//matiere[@code='SOA301']/volumeHoraire/@tp", List.of("21"));
        q(r, "Q7  Nom complet de l'étudiant", "concat(/releve/etudiant/prenom, ' ', /releve/etudiant/nom)",
                List.of("Mohamed Yassine Essafi"));
        q(r, "Q8  Matières où la note est ≥ 16", "//matiere[note >= 16]/@code", List.of("ANG305", "GLO306", "JEE302", "SOA301"));
        q(r, "Q9  Meilleure note", "//matiere[not(note < //matiere/note)]/nom", List.of("Anglais"));
        q(r, "Q10 Mention et décision", "concat(//resultat/mention, ' – ', //resultat/decision)", List.of("Bien – Admis"));
        Document c = charger("cv_exemple.xml");
        q(c, "Q11 CV : compétences ≥ 80 %", "//competence[pourcentage >= 80]/@code", List.of("JAVA", "XML", "GL", "ANG"));
        q(c, "Q12 CV : niveau d'anglais", "//langue[. = 'Anglais']/@niveau", List.of("B2"));
        q(c, "Q13 CV : nombre de certificats", "count(//certificat)", List.of("2"));
        q(c, "Q14 CV : meilleure compétence non transversale",
                "//competence[@transversale='false' and not(pourcentage < //competence[@transversale='false']/pourcentage)]/nom",
                List.of("XML et services web"));

        System.out.println(erreurs == 0 ? "\nTOUT EST CONFORME" : "\n" + erreurs + " ERREUR(S)");
        System.exit(erreurs == 0 ? 0 : 1);
    }

    static void valider(String xml, String xsd) {
        try {
            SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI).newSchema(new File(xsd))
                    .newValidator().validate(new StreamSource(new File(xml)));
            System.out.println("[OK] " + xml + " est valide selon " + xsd);
        } catch (Exception e) {
            erreurs++;
            System.out.println("[KO] " + xml + " : " + e.getMessage());
        }
    }

    static void rejeter(String cas, String contenu, String xsd) {
        try {
            SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI).newSchema(new File(xsd))
                    .newValidator().validate(new StreamSource(new StringReader(contenu)));
            erreurs++;
            System.out.println("[KO] " + cas + " : accepté à tort");
        } catch (Exception e) {
            System.out.println("[OK] " + cas + " → rejeté : " + e.getMessage());
        }
    }

    static Document charger(String fichier) throws Exception {
        return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new File(fichier));
    }

    static void q(Document d, String titre, String expr, List<String> attendu) throws Exception {
        XPath xp = XPathFactory.newInstance().newXPath();
        List<String> res = new ArrayList<>();
        try {
            NodeList nl = (NodeList) xp.evaluate(expr, d, XPathConstants.NODESET);
            for (int i = 0; i < nl.getLength(); i++) {
                Node n = nl.item(i);
                res.add(n.getNodeType() == Node.ATTRIBUTE_NODE ? n.getNodeValue() : n.getTextContent().trim());
            }
        } catch (XPathExpressionException e) {
            res.add(xp.evaluate(expr, d));
        }
        boolean ok = res.equals(attendu);
        if (!ok) erreurs++;
        System.out.println((ok ? "[OK] " : "[KO] ") + titre + "\n     " + expr + "\n     → " + res
                + (ok ? "" : "   (attendu " + attendu + ")"));
    }
}
