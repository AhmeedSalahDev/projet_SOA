package fss.notafss.calcul.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Objet métier échangé dans la requête SOAP : une matière, son coefficient et la note obtenue.
 * JAXB le convertit en XML (élément &lt;lignes&gt;) et le XSD généré décrit son type "ligneNote".
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ligneNote", propOrder = {"matiere", "coefficient", "note"})
public class LigneNote {

    @XmlElement(required = true)
    private String matiere;

    @XmlElement(required = true)
    private double coefficient;

    @XmlElement(required = true)
    private double note;

    public LigneNote() {
    }

    public LigneNote(String matiere, double coefficient, double note) {
        this.matiere = matiere;
        this.coefficient = coefficient;
        this.note = note;
    }

    public String getMatiere() { return matiere; }
    public void setMatiere(String matiere) { this.matiere = matiere; }

    public double getCoefficient() { return coefficient; }
    public void setCoefficient(double coefficient) { this.coefficient = coefficient; }

    public double getNote() { return note; }
    public void setNote(double note) { this.note = note; }
}
