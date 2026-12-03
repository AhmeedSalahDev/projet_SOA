package fss.notafss.notes.dto;

/** Certificat valorisé par une offre et son bonus en points (0 à 10). */
public class BonusDTO {

    private Long certificatId;
    /** Renseigné en sortie, ignoré en entrée. */
    private String code;
    private double bonus;

    public BonusDTO() {
    }

    public BonusDTO(Long certificatId, double bonus) {
        this.certificatId = certificatId;
        this.bonus = bonus;
    }

    public Long getCertificatId() { return certificatId; }
    public void setCertificatId(Long certificatId) { this.certificatId = certificatId; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public double getBonus() { return bonus; }
    public void setBonus(double bonus) { this.bonus = bonus; }
}
