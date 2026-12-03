package fss.notafss.notes.dto;

/** Corps JSON uniforme des erreurs : {"status":404,"erreur":"Not Found","message":"..."}. */
public class ErreurDTO {

    private int status;
    private String erreur;
    private String message;

    public ErreurDTO() {
    }

    public ErreurDTO(int status, String erreur, String message) {
        this.status = status;
        this.erreur = erreur;
        this.message = message;
    }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getErreur() { return erreur; }
    public void setErreur(String erreur) { this.erreur = erreur; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
