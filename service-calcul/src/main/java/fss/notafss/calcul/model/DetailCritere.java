package fss.notafss.calcul.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/** Explication du score critère par critère (affichée dans l'IHM). */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "detailCritere",
         propOrder = {"competence", "poids", "poidsEffectif", "pourcentage", "contribution", "retire"})
public class DetailCritere {

    @XmlElement(required = true)
    private String competence;
    @XmlElement(required = true)
    private int poids;
    /** Poids après retrait des critères transversaux (stage), ramené sur 100. */
    @XmlElement(required = true)
    private double poidsEffectif;
    private Double pourcentage;
    /** Points apportés au score de base. */
    @XmlElement(required = true)
    private double contribution;
    /** Vrai si le critère est ignoré (compétence transversale pour un stage). */
    @XmlElement(required = true)
    private boolean retire;

    public DetailCritere() {
    }

    public DetailCritere(String competence, int poids, double poidsEffectif, Double pourcentage,
                         double contribution, boolean retire) {
        this.competence = competence;
        this.poids = poids;
        this.poidsEffectif = poidsEffectif;
        this.pourcentage = pourcentage;
        this.contribution = contribution;
        this.retire = retire;
    }

    public String getCompetence() { return competence; }
    public void setCompetence(String competence) { this.competence = competence; }
    public int getPoids() { return poids; }
    public void setPoids(int poids) { this.poids = poids; }
    public double getPoidsEffectif() { return poidsEffectif; }
    public void setPoidsEffectif(double poidsEffectif) { this.poidsEffectif = poidsEffectif; }
    public Double getPourcentage() { return pourcentage; }
    public void setPourcentage(Double pourcentage) { this.pourcentage = pourcentage; }
    public double getContribution() { return contribution; }
    public void setContribution(double contribution) { this.contribution = contribution; }
    public boolean isRetire() { return retire; }
    public void setRetire(boolean retire) { this.retire = retire; }
}
