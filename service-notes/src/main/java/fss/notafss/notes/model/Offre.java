package fss.notafss.notes.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Entité JPA : une offre de stage ou d'emploi avec ses critères pondérés et ses certificats valorisés. */
@Entity
@Table(name = "offres")
public class Offre implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 12)
    private String reference;

    @Column(nullable = false, length = 120)
    private String titre;

    @Column(nullable = false, length = 80)
    private String entreprise;

    /** STAGE ou EMPLOI. */
    @Column(nullable = false, length = 6)
    private String type;

    @Column(nullable = false)
    private int places;

    @Column(length = 30)
    private String langue;

    @Column(name = "niveau_min", length = 2)
    private String niveauMin;

    @OneToMany(mappedBy = "offre", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<Critere> criteres = new ArrayList<>();

    @OneToMany(mappedBy = "offre", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<OffreCertificat> bonus = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public String getLangue() { return langue; }
    public void setLangue(String langue) { this.langue = langue; }
    public String getNiveauMin() { return niveauMin; }
    public void setNiveauMin(String niveauMin) { this.niveauMin = niveauMin; }
    public List<Critere> getCriteres() { return criteres; }
    public void setCriteres(List<Critere> criteres) { this.criteres = criteres; }
    public List<OffreCertificat> getBonus() { return bonus; }
    public void setBonus(List<OffreCertificat> bonus) { this.bonus = bonus; }
}
