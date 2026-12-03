package fss.notafss.notes.dto;

/** Détail du score pour un critère (poids effectif, contribution, critère retiré pour un stage). */
public class DetailCritereDTO {

    private String competence;
    private int poids;
    private double poidsEffectif;
    private Double pourcentage;
    private double contribution;
    private boolean retire;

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
