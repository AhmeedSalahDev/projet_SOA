package fss.notafss.releves.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/** &lt;matiere code="SOA301" coefficient="3.0"&gt;&lt;nom/&gt;&lt;note/&gt;&lt;statut/&gt;&lt;/matiere&gt; */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"nom", "note", "statut"})
public class MatiereNote {

    @XmlAttribute(required = true)
    private String code;

    @XmlAttribute(required = true)
    private double coefficient;

    @XmlElement(required = true)
    private String nom;

    @XmlElement(required = true)
    private double note;

    @XmlElement(required = true)
    private String statut;

    public MatiereNote() {
    }

    public MatiereNote(String code, double coefficient, String nom, double note, String statut) {
        this.code = code;
        this.coefficient = coefficient;
        this.nom = nom;
        this.note = note;
        this.statut = statut;
    }

    public String getCode() { return code; }
    public double getCoefficient() { return coefficient; }
    public String getNom() { return nom; }
    public double getNote() { return note; }
    public String getStatut() { return statut; }
}
