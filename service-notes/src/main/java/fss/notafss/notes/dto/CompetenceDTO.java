package fss.notafss.notes.dto;

import java.util.ArrayList;
import java.util.List;

/** Une compétence du profil : pourcentage calculé à partir des notes (null si non évaluée). */
public class CompetenceDTO {

    private String code;
    private String nom;
    private boolean transversale;
    private Double pourcentage;
    private List<String> matieres = new ArrayList<>();

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public boolean isTransversale() { return transversale; }
    public void setTransversale(boolean transversale) { this.transversale = transversale; }
    public Double getPourcentage() { return pourcentage; }
    public void setPourcentage(Double pourcentage) { this.pourcentage = pourcentage; }
    public List<String> getMatieres() { return matieres; }
    public void setMatieres(List<String> matieres) { this.matieres = matieres; }
}
