package fss.notafss.notes.dto;

import java.util.ArrayList;
import java.util.List;

/** Demande de score pour un étudiant et une offre (convertie en requête SOAP calculerScore). */
public class DemandeScoreDTO {

    private String typeOffre;
    private String niveauRequis;
    private String niveauEtudiant;
    private List<CritereScoreDTO> criteres = new ArrayList<>();
    private List<Double> bonusObtenus = new ArrayList<>();

    public String getTypeOffre() { return typeOffre; }
    public void setTypeOffre(String typeOffre) { this.typeOffre = typeOffre; }
    public String getNiveauRequis() { return niveauRequis; }
    public void setNiveauRequis(String niveauRequis) { this.niveauRequis = niveauRequis; }
    public String getNiveauEtudiant() { return niveauEtudiant; }
    public void setNiveauEtudiant(String niveauEtudiant) { this.niveauEtudiant = niveauEtudiant; }
    public List<CritereScoreDTO> getCriteres() { return criteres; }
    public void setCriteres(List<CritereScoreDTO> criteres) { this.criteres = criteres; }
    public List<Double> getBonusObtenus() { return bonusObtenus; }
    public void setBonusObtenus(List<Double> bonusObtenus) { this.bonusObtenus = bonusObtenus; }
}
