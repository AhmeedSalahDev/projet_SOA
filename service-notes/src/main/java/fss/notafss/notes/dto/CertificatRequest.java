package fss.notafss.notes.dto;

/** Corps JSON de POST /etudiants/{id}/certificats. */
public class CertificatRequest {

    private Long certificatId;
    private Integer annee;

    public CertificatRequest() {
    }

    public CertificatRequest(Long certificatId, Integer annee) {
        this.certificatId = certificatId;
        this.annee = annee;
    }

    public Long getCertificatId() { return certificatId; }
    public void setCertificatId(Long certificatId) { this.certificatId = certificatId; }
    public Integer getAnnee() { return annee; }
    public void setAnnee(Integer annee) { this.annee = annee; }
}
