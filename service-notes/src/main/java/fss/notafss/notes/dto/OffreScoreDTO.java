package fss.notafss.notes.dto;

/** Une offre vue par un étudiant : son score et s'il est compatible (non éliminé et score ≥ 50). */
public class OffreScoreDTO {

    private Long offreId;
    private String reference;
    private String titre;
    private String entreprise;
    private String type;
    private double score;
    private boolean incomplet;
    private boolean elimine;
    private String motif;
    private boolean compatible;

    public Long getOffreId() { return offreId; }
    public void setOffreId(Long offreId) { this.offreId = offreId; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getEntreprise() { return entreprise; }
    public void setEntreprise(String entreprise) { this.entreprise = entreprise; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
    public boolean isIncomplet() { return incomplet; }
    public void setIncomplet(boolean incomplet) { this.incomplet = incomplet; }
    public boolean isElimine() { return elimine; }
    public void setElimine(boolean elimine) { this.elimine = elimine; }
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
    public boolean isCompatible() { return compatible; }
    public void setCompatible(boolean compatible) { this.compatible = compatible; }
}
