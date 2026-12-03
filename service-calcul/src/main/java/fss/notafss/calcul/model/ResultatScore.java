package fss.notafss.calcul.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

import java.util.ArrayList;
import java.util.List;

/** Score officiel d'un étudiant pour une offre, renvoyé par le service SOAP. */
@XmlRootElement(name = "resultatScore")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "resultatScore",
         propOrder = {"score", "base", "bonus", "incomplet", "elimine", "motif", "details"})
public class ResultatScore {

    @XmlElement(required = true)
    private double score;
    @XmlElement(required = true)
    private double base;
    @XmlElement(required = true)
    private double bonus;
    /** Vrai si au moins une compétence demandée n'a pas été évaluée (comptée 0). */
    @XmlElement(required = true)
    private boolean incomplet;
    /** Vrai si le seuil de langue n'est pas atteint. */
    @XmlElement(required = true)
    private boolean elimine;
    private String motif;
    @XmlElement(name = "detail")
    private List<DetailCritere> details = new ArrayList<>();

    public ResultatScore() {
    }

    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
    public double getBase() { return base; }
    public void setBase(double base) { this.base = base; }
    public double getBonus() { return bonus; }
    public void setBonus(double bonus) { this.bonus = bonus; }
    public boolean isIncomplet() { return incomplet; }
    public void setIncomplet(boolean incomplet) { this.incomplet = incomplet; }
    public boolean isElimine() { return elimine; }
    public void setElimine(boolean elimine) { this.elimine = elimine; }
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
    public List<DetailCritere> getDetails() { return details; }
    public void setDetails(List<DetailCritere> details) { this.details = details; }
}
