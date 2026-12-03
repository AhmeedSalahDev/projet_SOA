package fss.notafss.notes.dto;

import fss.notafss.notes.model.Certificat;

/** Certificat (référentiel, ou obtenu par un étudiant avec l'année). */
public class CertificatDTO {

    private Long id;
    private String code;
    private String nom;
    private String organisme;
    private Integer annee;

    public static CertificatDTO de(Certificat c, Integer annee) {
        CertificatDTO d = new CertificatDTO();
        d.id = c.getId();
        d.code = c.getCode();
        d.nom = c.getNom();
        d.organisme = c.getOrganisme();
        d.annee = annee;
        return d;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getOrganisme() { return organisme; }
    public void setOrganisme(String organisme) { this.organisme = organisme; }
    public Integer getAnnee() { return annee; }
    public void setAnnee(Integer annee) { this.annee = annee; }
}
