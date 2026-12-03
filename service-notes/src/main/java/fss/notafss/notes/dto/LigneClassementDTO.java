package fss.notafss.notes.dto;

import java.util.ArrayList;
import java.util.List;

/** Une ligne du classement : rang, étudiant, score détaillé et décision. */
public class LigneClassementDTO {

    private int rang;
    private Long etudiantId;
    private String matricule;
    private String nom;
    private String prenom;
    private double score;
    private double base;
    private double bonus;
    private boolean incomplet;
    private boolean elimine;
    private String motif;
    /** RETENU, LISTE_ATTENTE, NON_RETENU ou ELIMINE. */
    private String decision;
    private List<DetailCritereDTO> details = new ArrayList<>();

    public int getRang() { return rang; }
    public void setRang(int rang) { this.rang = rang; }
    public Long getEtudiantId() { return etudiantId; }
    public void setEtudiantId(Long etudiantId) { this.etudiantId = etudiantId; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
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
    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }
    public List<DetailCritereDTO> getDetails() { return details; }
    public void setDetails(List<DetailCritereDTO> details) { this.details = details; }
}
