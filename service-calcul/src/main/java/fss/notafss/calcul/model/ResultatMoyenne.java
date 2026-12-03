package fss.notafss.calcul.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Objet métier renvoyé par le service SOAP, sérialisé en XML par JAXB.
 */
@XmlRootElement(name = "resultatMoyenne")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "resultatMoyenne",
         propOrder = {"moyenne", "mention", "decision", "totalCoefficients", "nombreMatieres"})
public class ResultatMoyenne {

    @XmlElement(required = true)
    private double moyenne;

    @XmlElement(required = true)
    private String mention;

    @XmlElement(required = true)
    private String decision;

    @XmlElement(required = true)
    private double totalCoefficients;

    @XmlElement(required = true)
    private int nombreMatieres;

    public ResultatMoyenne() {
    }

    public ResultatMoyenne(double moyenne, String mention, String decision,
                           double totalCoefficients, int nombreMatieres) {
        this.moyenne = moyenne;
        this.mention = mention;
        this.decision = decision;
        this.totalCoefficients = totalCoefficients;
        this.nombreMatieres = nombreMatieres;
    }

    public double getMoyenne() { return moyenne; }
    public void setMoyenne(double moyenne) { this.moyenne = moyenne; }

    public String getMention() { return mention; }
    public void setMention(String mention) { this.mention = mention; }

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }

    public double getTotalCoefficients() { return totalCoefficients; }
    public void setTotalCoefficients(double totalCoefficients) { this.totalCoefficients = totalCoefficients; }

    public int getNombreMatieres() { return nombreMatieres; }
    public void setNombreMatieres(int nombreMatieres) { this.nombreMatieres = nombreMatieres; }
}
