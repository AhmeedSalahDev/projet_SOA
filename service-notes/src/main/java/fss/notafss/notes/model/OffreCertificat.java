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

/** Entité JPA : certificat valorisé par une offre, avec son bonus (0 à 10 points). */
@Entity
@Table(name = "offre_certificats",
       uniqueConstraints = @UniqueConstraint(name = "uq_offre_cert", columnNames = {"offre_id", "certificat_id"}))
public class OffreCertificat implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "offre_id")
    @JsonbTransient
    private Offre offre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "certificat_id")
    private Certificat certificat;

    @Column(nullable = false)
    private double bonus;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    @JsonbTransient
    public Offre getOffre() { return offre; }
    public void setOffre(Offre offre) { this.offre = offre; }
    public Certificat getCertificat() { return certificat; }
    public void setCertificat(Certificat certificat) { this.certificat = certificat; }
    public double getBonus() { return bonus; }
    public void setBonus(double bonus) { this.bonus = bonus; }
}
