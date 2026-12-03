package fss.notafss.releves.dto;

import java.util.ArrayList;
import java.util.List;

/** JSON reçu du service Notes : le résultat d'un étudiant (calculé par le service SOAP). */
public class ResultatNotes {

    private Long etudiantId;
    private String matricule;
    private String nom;
    private String prenom;
    private List<LigneNotes> lignes = new ArrayList<>();
    private double moyenne;
    private String mention;
    private String decision;

    public Long getEtudiantId() { return etudiantId; }
    public void setEtudiantId(Long etudiantId) { this.etudiantId = etudiantId; }

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public List<LigneNotes> getLignes() { return lignes; }
    public void setLignes(List<LigneNotes> lignes) { this.lignes = lignes; }

    public double getMoyenne() { return moyenne; }
    public void setMoyenne(double moyenne) { this.moyenne = moyenne; }

    public String getMention() { return mention; }
    public void setMention(String mention) { this.mention = mention; }

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }
}
