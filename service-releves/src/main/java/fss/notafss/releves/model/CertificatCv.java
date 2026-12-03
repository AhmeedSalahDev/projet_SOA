package fss.notafss.releves.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/** &lt;certificat code="ORA-JSE17" annee="2026"&gt;&lt;nom/&gt;&lt;organisme/&gt;&lt;/certificat&gt; */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"nom", "organisme"})
public class CertificatCv {

    @XmlAttribute(required = true)
    private String code;

    @XmlAttribute
    private Integer annee;

    @XmlElement(required = true)
    private String nom;

    @XmlElement(required = true)
    private String organisme;

    public CertificatCv() {
    }

    public CertificatCv(String code, String nom, String organisme, Integer annee) {
        this.code = code;
        this.nom = nom;
        this.organisme = organisme;
        this.annee = annee;
    }

    public String getCode() { return code; }
    public Integer getAnnee() { return annee; }
    public String getNom() { return nom; }
    public String getOrganisme() { return organisme; }
}
