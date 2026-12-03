package fss.notafss.releves.dto;

/** Certificat du profil reçu du service Notes (JSON). */
public class CertificatNotes {

    private Long id;
    private String code;
    private String nom;
    private String organisme;
    private Integer annee;

    public CertificatNotes() {
    }

    public CertificatNotes(Long id, String code, String nom, String organisme, Integer annee) {
        this.id = id;
        this.code = code;
        this.nom = nom;
        this.organisme = organisme;
        this.annee = annee;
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
