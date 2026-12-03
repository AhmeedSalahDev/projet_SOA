package fss.notafss.calcul.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/** Un critère d'une offre : poids (en %) d'une compétence et pourcentage obtenu par l'étudiant. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "critereScore", propOrder = {"competence", "poids", "pourcentage", "transversale"})
public class CritereScore {

    @XmlElement(required = true)
    private String competence;
    @XmlElement(required = true)
    private int poids;
    /** Absent (null) si la compétence n'a pas été évaluée pour l'étudiant. */
    private Double pourcentage;
    @XmlElement(required = true)
    private boolean transversale;

    public CritereScore() {
    }

    public CritereScore(String competence, int poids, Double pourcentage, boolean transversale) {
        this.competence = competence;
        this.poids = poids;
        this.pourcentage = pourcentage;
        this.transversale = transversale;
    }

    public String getCompetence() { return competence; }
    public void setCompetence(String competence) { this.competence = competence; }
    public int getPoids() { return poids; }
    public void setPoids(int poids) { this.poids = poids; }
    public Double getPourcentage() { return pourcentage; }
    public void setPourcentage(Double pourcentage) { this.pourcentage = pourcentage; }
    public boolean isTransversale() { return transversale; }
    public void setTransversale(boolean transversale) { this.transversale = transversale; }
}
