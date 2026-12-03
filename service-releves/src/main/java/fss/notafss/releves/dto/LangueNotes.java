package fss.notafss.releves.dto;

/** Langue du profil reçu du service Notes (JSON). */
public class LangueNotes {

    private String langue;
    private String niveau;

    public LangueNotes() {
    }

    public LangueNotes(String langue, String niveau) {
        this.langue = langue;
        this.niveau = niveau;
    }

    public String getLangue() { return langue; }
    public void setLangue(String langue) { this.langue = langue; }
    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }
}
