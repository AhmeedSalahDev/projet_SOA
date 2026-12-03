package fss.notafss.notes.dto;

import java.util.ArrayList;
import java.util.List;

/** Classement des étudiants pour une offre (scores calculés par le service SOAP). */
public class ClassementDTO {

    private Long offreId;
    private String reference;
    private String titre;
    private String entreprise;
    private String type;
    private int places;
    private String calculeLe;
    private List<LigneClassementDTO> lignes = new ArrayList<>();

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
    public int getPlaces() { return places; }
    public void setPlaces(int places) { this.places = places; }
    public String getCalculeLe() { return calculeLe; }
    public void setCalculeLe(String calculeLe) { this.calculeLe = calculeLe; }
    public List<LigneClassementDTO> getLignes() { return lignes; }
    public void setLignes(List<LigneClassementDTO> lignes) { this.lignes = lignes; }
}
