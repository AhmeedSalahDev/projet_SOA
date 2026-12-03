package fss.notafss.notes.dto;

import fss.notafss.notes.model.Note;

/** Représentation JSON d'une note (évite d'exposer directement l'entité et ses relations). */
public class NoteDTO {

    private Long id;
    private Long etudiantId;
    private String etudiant;
    private Long matiereId;
    private String matiereCode;
    private String matiere;
    private double coefficient;
    private double valeur;

    public NoteDTO() {
    }

    public static NoteDTO de(Note n) {
        NoteDTO d = new NoteDTO();
        d.id = n.getId();
        d.etudiantId = n.getEtudiant().getId();
        d.etudiant = n.getEtudiant().getPrenom() + " " + n.getEtudiant().getNom();
        d.matiereId = n.getMatiere().getId();
        d.matiereCode = n.getMatiere().getCode();
        d.matiere = n.getMatiere().getNom();
        d.coefficient = n.getMatiere().getCoefficient();
        d.valeur = n.getValeur();
        return d;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getEtudiantId() { return etudiantId; }
    public void setEtudiantId(Long etudiantId) { this.etudiantId = etudiantId; }

    public String getEtudiant() { return etudiant; }
    public void setEtudiant(String etudiant) { this.etudiant = etudiant; }

    public Long getMatiereId() { return matiereId; }
    public void setMatiereId(Long matiereId) { this.matiereId = matiereId; }

    public String getMatiereCode() { return matiereCode; }
    public void setMatiereCode(String matiereCode) { this.matiereCode = matiereCode; }

    public String getMatiere() { return matiere; }
    public void setMatiere(String matiere) { this.matiere = matiere; }

    public double getCoefficient() { return coefficient; }
    public void setCoefficient(double coefficient) { this.coefficient = coefficient; }

    public double getValeur() { return valeur; }
    public void setValeur(double valeur) { this.valeur = valeur; }
}
