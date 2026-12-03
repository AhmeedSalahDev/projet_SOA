package fss.notafss.notes.dto;

import java.util.ArrayList;
import java.util.List;

/** Score calculé par le service Calcul (SOAP) pour un étudiant et une offre. */
public class ScoreDTO {

    private double score;
    private double base;
    private double bonus;
    private boolean incomplet;
    private boolean elimine;
    private String motif;
    private List<DetailCritereDTO> details = new ArrayList<>();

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
    public List<DetailCritereDTO> getDetails() { return details; }
    public void setDetails(List<DetailCritereDTO> details) { this.details = details; }
}
