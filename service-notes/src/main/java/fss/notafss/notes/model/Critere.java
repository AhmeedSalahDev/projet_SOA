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
import jakarta.persistence.UniqueConstraint;

import java.io.Serializable;

/** Entité JPA : poids (1 à 100) d'une compétence dans une offre ; la somme des poids d'une offre vaut 100. */
@Entity
@Table(name = "criteres",
       uniqueConstraints = @UniqueConstraint(name = "uq_criteres", columnNames = {"offre_id", "competence_id"}))
public class Critere implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "offre_id")
    @JsonbTransient
    private Offre offre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "competence_id")
    private Competence competence;

    @Column(nullable = false)
    private int poids;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    @JsonbTransient
    public Offre getOffre() { return offre; }
    public void setOffre(Offre offre) { this.offre = offre; }
    public Competence getCompetence() { return competence; }
    public void setCompetence(Competence competence) { this.competence = competence; }
    public int getPoids() { return poids; }
    public void setPoids(int poids) { this.poids = poids; }
}
