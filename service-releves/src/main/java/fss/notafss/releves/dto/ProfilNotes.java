package fss.notafss.releves.dto;

import java.util.ArrayList;
import java.util.List;

/** Profil d'employabilité reçu de GET /api/etudiants/{id}/competences (service Notes). */
public class ProfilNotes {

    private Long etudiantId;
    private String matricule;
    private String nom;
    private String prenom;
    private List<CompetenceNotes> competences = new ArrayList<>();
    private List<LangueNotes> langues = new ArrayList<>();
    private List<CertificatNotes> certificats = new ArrayList<>();

    public Long getEtudiantId() { return etudiantId; }
    public void setEtudiantId(Long etudiantId) { this.etudiantId = etudiantId; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public List<CompetenceNotes> getCompetences() { return competences; }
    public void setCompetences(List<CompetenceNotes> competences) { this.competences = competences; }
    public List<LangueNotes> getLangues() { return langues; }
    public void setLangues(List<LangueNotes> langues) { this.langues = langues; }
    public List<CertificatNotes> getCertificats() { return certificats; }
    public void setCertificats(List<CertificatNotes> certificats) { this.certificats = certificats; }
}
