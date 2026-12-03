package fss.notafss.releves.dto;

/** Compétence du profil reçu du service Notes (JSON). */
public class CompetenceNotes {

    private String code;
    private String nom;
    private boolean transversale;
    private Double pourcentage;

    public CompetenceNotes() {
    }

    public CompetenceNotes(String code, String nom, boolean transversale, Double pourcentage) {
        this.code = code;
        this.nom = nom;
        this.transversale = transversale;
        this.pourcentage = pourcentage;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public boolean isTransversale() { return transversale; }
    public void setTransversale(boolean transversale) { this.transversale = transversale; }
    public Double getPourcentage() { return pourcentage; }
    public void setPourcentage(Double pourcentage) { this.pourcentage = pourcentage; }
}
