package fss.notafss.notes.dto;

/** Langue d'un étudiant et son niveau CECRL. */
public class LangueDTO {

    private String langue;
    private String niveau;

    public LangueDTO() {
    }

    public LangueDTO(String langue, String niveau) {
        this.langue = langue;
        this.niveau = niveau;
    }

    public String getLangue() { return langue; }
    public void setLangue(String langue) { this.langue = langue; }
    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }
}
