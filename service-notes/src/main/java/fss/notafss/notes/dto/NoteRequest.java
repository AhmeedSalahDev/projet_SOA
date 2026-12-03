package fss.notafss.notes.dto;

/** Corps JSON reçu pour créer ou modifier une note : {"etudiantId":1,"matiereId":2,"valeur":14.5}. */
public class NoteRequest {

    private Long etudiantId;
    private Long matiereId;
    private Double valeur;

    public NoteRequest() {
    }

    public NoteRequest(Long etudiantId, Long matiereId, Double valeur) {
        this.etudiantId = etudiantId;
        this.matiereId = matiereId;
        this.valeur = valeur;
    }

    public Long getEtudiantId() { return etudiantId; }
    public void setEtudiantId(Long etudiantId) { this.etudiantId = etudiantId; }

    public Long getMatiereId() { return matiereId; }
    public void setMatiereId(Long matiereId) { this.matiereId = matiereId; }

    public Double getValeur() { return valeur; }
    public void setValeur(Double valeur) { this.valeur = valeur; }
}
