package fss.notafss.notes.dto;

/** Critère d'une offre en JSON : code de compétence et poids (en %). */
public class CritereDTO {

    private String competence;
    private int poids;
    /** Renseigné en sortie (compétence transversale ?), ignoré en entrée. */
    private Boolean transversale;

    public CritereDTO() {
    }

    public CritereDTO(String competence, int poids) {
        this.competence = competence;
        this.poids = poids;
    }

    public String getCompetence() { return competence; }
    public void setCompetence(String competence) { this.competence = competence; }
    public int getPoids() { return poids; }
    public void setPoids(int poids) { this.poids = poids; }
    public Boolean getTransversale() { return transversale; }
    public void setTransversale(Boolean transversale) { this.transversale = transversale; }
}
