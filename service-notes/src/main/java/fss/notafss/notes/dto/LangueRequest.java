package fss.notafss.notes.dto;

/** Corps JSON de POST /etudiants/{id}/langues. */
public class LangueRequest {

    private String langue;
    private String niveau;

    public LangueRequest() {
    }

    public LangueRequest(String langue, String niveau) {
        this.langue = langue;
        this.niveau = niveau;
    }

    public String getLangue() { return langue; }
    public void setLangue(String langue) { this.langue = langue; }
    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }
}
