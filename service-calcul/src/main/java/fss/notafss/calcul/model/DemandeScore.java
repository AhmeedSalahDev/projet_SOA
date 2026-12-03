package fss.notafss.calcul.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import java.util.ArrayList;
import java.util.List;

/** Données envoyées au service Calcul pour obtenir le score d'un étudiant pour une offre. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "demandeScore",
         propOrder = {"typeOffre", "niveauRequis", "niveauEtudiant", "criteres", "bonusObtenus"})
public class DemandeScore {

    /** STAGE ou EMPLOI. */
    @XmlElement(required = true)
    private String typeOffre;
    /** Niveau CECRL exigé par l'offre (A1..C2), absent si aucune exigence. */
    private String niveauRequis;
    /** Niveau CECRL de l'étudiant dans la langue de l'offre, absent s'il ne la parle pas. */
    private String niveauEtudiant;
    @XmlElement(name = "critere", required = true)
    private List<CritereScore> criteres = new ArrayList<>();
    /** Bonus des certificats valorisés par l'offre que l'étudiant possède. */
    @XmlElement(name = "bonus")
    private List<Double> bonusObtenus = new ArrayList<>();

    public DemandeScore() {
    }

    public DemandeScore(String typeOffre, String niveauRequis, String niveauEtudiant,
                        List<CritereScore> criteres, List<Double> bonusObtenus) {
        this.typeOffre = typeOffre;
        this.niveauRequis = niveauRequis;
        this.niveauEtudiant = niveauEtudiant;
        this.criteres = criteres;
        this.bonusObtenus = bonusObtenus;
    }

    public String getTypeOffre() { return typeOffre; }
    public void setTypeOffre(String typeOffre) { this.typeOffre = typeOffre; }
    public String getNiveauRequis() { return niveauRequis; }
    public void setNiveauRequis(String niveauRequis) { this.niveauRequis = niveauRequis; }
    public String getNiveauEtudiant() { return niveauEtudiant; }
    public void setNiveauEtudiant(String niveauEtudiant) { this.niveauEtudiant = niveauEtudiant; }
    public List<CritereScore> getCriteres() { return criteres; }
    public void setCriteres(List<CritereScore> criteres) { this.criteres = criteres; }
    public List<Double> getBonusObtenus() { return bonusObtenus; }
    public void setBonusObtenus(List<Double> bonusObtenus) { this.bonusObtenus = bonusObtenus; }
}
