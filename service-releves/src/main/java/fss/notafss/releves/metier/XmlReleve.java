package fss.notafss.releves.metier;

import fss.notafss.releves.exception.ApiException;
import fss.notafss.releves.model.Releve;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.io.StringReader;
import java.io.StringWriter;

/**
 * Passage objet ↔ XML du relevé :
 *  - JAXB (marshalling) transforme l'objet Releve en document XML ;
 *  - JAXP valide ce document avec releve.xsd et le prépare pour XPath.
 */
public final class XmlReleve {

    private static final Schema SCHEMA = chargerSchema();

    private XmlReleve() {
    }

    private static Schema chargerSchema() {
        try {
            return SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI)
                    .newSchema(XmlReleve.class.getResource("/releve.xsd"));
        } catch (SAXException e) {
            throw new IllegalStateException("releve.xsd illisible", e);
        }
    }

    /** JAXB : objet → XML (indenté, UTF-8), validé par le XSD pendant la sérialisation. */
    public static String versXml(Releve releve) {
        try {
            Marshaller m = JAXBContext.newInstance(Releve.class).createMarshaller();
            m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
            m.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");
            m.setSchema(SCHEMA);
            StringWriter w = new StringWriter();
            m.marshal(releve, w);
            return w.toString();
        } catch (JAXBException e) {
            Throwable cause = e.getLinkedException() != null ? e.getLinkedException() : e;
            throw new ApiException(500, "Relevé non conforme au XSD : " + cause.getMessage());
        }
    }

    /** Validation JAXP d'un document XML avec releve.xsd. */
    public static void valider(String xml) {
        try {
            SCHEMA.newValidator().validate(new StreamSource(new StringReader(xml)));
        } catch (Exception e) {
            throw new ApiException(500, "Relevé non conforme au XSD : " + e.getMessage());
        }
    }

    /** Analyse le XML en arbre DOM (pour les requêtes XPath). */
    public static Document versDocument(String xml) {
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            return f.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
        } catch (Exception e) {
            throw new ApiException(500, "XML illisible : " + e.getMessage());
        }
    }
}
