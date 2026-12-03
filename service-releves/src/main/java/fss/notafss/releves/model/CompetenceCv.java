package fss.notafss.releves.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/** &lt;competence code="JAVA" transversale="false" evaluee="true"&gt;&lt;nom/&gt;&lt;pourcentage/&gt;&lt;/competence&gt; */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"nom", "pourcentage"})
public class CompetenceCv {

    @XmlAttribute(required = true)
    private String code;

    @XmlAttribute(required = true)
    private boolean transversale;

    @XmlAttribute(required = true)
    private boolean evaluee;

    @XmlElement(required = true)
    private String nom;

    /** Absent du XML si la compétence n'a pas été évaluée. */
    private Double pourcentage;

    public CompetenceCv() {
    }

    public CompetenceCv(String code, String nom, boolean transversale, Double pourcentage) {
        this.code = code;
        this.nom = nom;
        this.transversale = transversale;
        this.pourcentage = pourcentage;
        this.evaluee = pourcentage != null;
    }

    public String getCode() { return code; }
    public String getNom() { return nom; }
    public boolean isTransversale() { return transversale; }
    public boolean isEvaluee() { return evaluee; }
    public Double getPourcentage() { return pourcentage; }
}
