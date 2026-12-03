package fss.notafss.notes.dto;

/** Critère envoyé au service Calcul : compétence, poids, pourcentage de l'étudiant (null si non évaluée). */
public class CritereScoreDTO {

    private String competence;
    private int poids;
    private Double pourcentage;
    private boolean transversale;

    public CritereScoreDTO() {
    }

    public CritereScoreDTO(String competence, int poids, Double pourcentage, boolean transversale) {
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
