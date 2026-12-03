package fss.notafss.notes.model;

import jakarta.json.bind.annotation.JsonbTransient;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.io.Serializable;

/** Entité JPA : une matière avec son code (ex. SOA301) et son coefficient (1 à 5). */
@Entity
@Table(name = "matieres")
public class Matiere implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 6)
    private String code;

    @Column(nullable = false, length = 80)
    private String nom;

    @Column(nullable = false)
    private double coefficient;

    /** Compétence alimentée par cette matière (employabilité) ; peut être absente. */
    @ManyToOne
    @JoinColumn(name = "competence_id")
    @JsonbTransient
    private Competence competence;

    public Matiere() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public double getCoefficient() { return coefficient; }
    public void setCoefficient(double coefficient) { this.coefficient = coefficient; }

    @JsonbTransient
    public Competence getCompetence() { return competence; }
    public void setCompetence(Competence competence) { this.competence = competence; }

    /** Code de la compétence, exposé en JSON à la place de l'entité. */
    public String getCompetenceCode() { return competence == null ? null : competence.getCode(); }
}
