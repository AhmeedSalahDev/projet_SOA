package fss.notafss.notes.model;

import jakarta.json.bind.annotation.JsonbTransient;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Entité JPA : une compétence recherchée par les employeurs (Java, XML, C…), alimentée par des matières. */
@Entity
@Table(name = "competences")
public class Competence implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 4)
    private String code;

    @Column(nullable = false, length = 60)
    private String nom;

    /** Compétence transversale (ex. Anglais) : ignorée dans le score d'un stage. */
    @Column(nullable = false)
    private boolean transversale;

    @OneToMany(mappedBy = "competence")
    @JsonbTransient
    private List<Matiere> matieres = new ArrayList<>();

    public Competence() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public boolean isTransversale() { return transversale; }
    public void setTransversale(boolean transversale) { this.transversale = transversale; }
    @JsonbTransient
    public List<Matiere> getMatieres() { return matieres; }
    public void setMatieres(List<Matiere> matieres) { this.matieres = matieres; }
}
