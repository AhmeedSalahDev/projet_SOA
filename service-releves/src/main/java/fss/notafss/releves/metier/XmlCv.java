package fss.notafss.releves.metier;

import fss.notafss.releves.exception.ApiException;
import fss.notafss.releves.model.Cv;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.io.StringReader;
import java.io.StringWriter;

/** Passage objet ↔ XML du CV : JAXB (marshalling) + validation JAXP avec cv.xsd. */
public final class XmlCv {

    private static final Schema SCHEMA = chargerSchema();

    private XmlCv() {
    }

    private static Schema chargerSchema() {
        try {
            return SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI)
                    .newSchema(XmlCv.class.getResource("/cv.xsd"));
        } catch (SAXException e) {
            throw new IllegalStateException("cv.xsd illisible", e);
        }
    }

    /** JAXB : objet → XML (indenté, UTF-8), validé par cv.xsd pendant la sérialisation. */
    public static String versXml(Cv cv) {
        try {
            Marshaller m = JAXBContext.newInstance(Cv.class).createMarshaller();
            m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
            m.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");
            m.setSchema(SCHEMA);
            StringWriter w = new StringWriter();
            m.marshal(cv, w);
            return w.toString();
        } catch (JAXBException e) {
            Throwable cause = e.getLinkedException() != null ? e.getLinkedException() : e;
            throw new ApiException(500, "CV non conforme au XSD : " + cause.getMessage());
        }
    }

    public static void valider(String xml) {
        try {
            SCHEMA.newValidator().validate(new StreamSource(new StringReader(xml)));
        } catch (Exception e) {
            throw new ApiException(500, "CV non conforme au XSD : " + e.getMessage());
        }
    }

    public static Document versDocument(String xml) {
        return XmlReleve.versDocument(xml);
    }
}
