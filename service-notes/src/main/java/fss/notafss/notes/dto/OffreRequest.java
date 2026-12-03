package fss.notafss.notes.dto;

import java.util.ArrayList;
import java.util.List;

/** Corps JSON de POST / PUT /offres. */
public class OffreRequest {

    private String reference;
    private String titre;
    private String entreprise;
    private String type;
    private Integer places;
    private String langue;
    private String niveauMin;
    private List<CritereDTO> criteres = new ArrayList<>();
    private List<BonusDTO> bonus = new ArrayList<>();

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getEntreprise() { return entreprise; }
    public void setEntreprise(String entreprise) { this.entreprise = entreprise; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Integer getPlaces() { return places; }
    public void setPlaces(Integer places) { this.places = places; }
    public String getLangue() { return langue; }
    public void setLangue(String langue) { this.langue = langue; }
    public String getNiveauMin() { return niveauMin; }
    public void setNiveauMin(String niveauMin) { this.niveauMin = niveauMin; }
    public List<CritereDTO> getCriteres() { return criteres; }
    public void setCriteres(List<CritereDTO> criteres) { this.criteres = criteres; }
    public List<BonusDTO> getBonus() { return bonus; }
    public void setBonus(List<BonusDTO> bonus) { this.bonus = bonus; }
}
