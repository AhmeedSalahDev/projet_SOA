package fss.notafss.notes.dto;

/** Détail d'une matière dans le résultat d'un étudiant. */
public class LigneResultatDTO {

    private String code;
    private String matiere;
    private double coefficient;
    private double note;

    public LigneResultatDTO() {
    }

    public LigneResultatDTO(String code, String matiere, double coefficient, double note) {
        this.code = code;
        this.matiere = matiere;
        this.coefficient = coefficient;
        this.note = note;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getMatiere() { return matiere; }
    public void setMatiere(String matiere) { this.matiere = matiere; }

    public double getCoefficient() { return coefficient; }
    public void setCoefficient(double coefficient) { this.coefficient = coefficient; }

    public double getNote() { return note; }
    public void setNote(double note) { this.note = note; }
}
