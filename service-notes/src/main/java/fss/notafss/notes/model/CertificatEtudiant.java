package fss.notafss.notes.model;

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

/** Entité JPA : un certificat obtenu par un étudiant (une seule fois par certificat). */
@Entity
@Table(name = "certificats_etudiant",
       uniqueConstraints = @UniqueConstraint(name = "uq_cert_etu", columnNames = {"etudiant_id", "certificat_id"}))
public class CertificatEtudiant implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "etudiant_id")
    private Etudiant etudiant;

    @ManyToOne(optional = false)
    @JoinColumn(name = "certificat_id")
    private Certificat certificat;

    @Column
    private Integer annee;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Etudiant getEtudiant() { return etudiant; }
    public void setEtudiant(Etudiant etudiant) { this.etudiant = etudiant; }
    public Certificat getCertificat() { return certificat; }
    public void setCertificat(Certificat certificat) { this.certificat = certificat; }
    public Integer getAnnee() { return annee; }
    public void setAnnee(Integer annee) { this.annee = annee; }
}
