package fss.notafss.notes.dto;

import java.util.ArrayList;
import java.util.List;

/** Profil d'employabilité d'un étudiant : compétences en %, langues, certificats. */
public class ProfilDTO {

    private Long etudiantId;
    private String matricule;
    private String nom;
    private String prenom;
    private List<CompetenceDTO> competences = new ArrayList<>();
    private List<LangueDTO> langues = new ArrayList<>();
    private List<CertificatDTO> certificats = new ArrayList<>();

    public Long getEtudiantId() { return etudiantId; }
    public void setEtudiantId(Long etudiantId) { this.etudiantId = etudiantId; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public List<CompetenceDTO> getCompetences() { return competences; }
    public void setCompetences(List<CompetenceDTO> competences) { this.competences = competences; }
    public List<LangueDTO> getLangues() { return langues; }
    public void setLangues(List<LangueDTO> langues) { this.langues = langues; }
    public List<CertificatDTO> getCertificats() { return certificats; }
    public void setCertificats(List<CertificatDTO> certificats) { this.certificats = certificats; }
}
