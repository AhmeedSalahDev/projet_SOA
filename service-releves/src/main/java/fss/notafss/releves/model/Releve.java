package fss.notafss.releves.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

import java.util.ArrayList;
import java.util.List;

/** Relevé de notes officiel : racine du document XML produit par JAXB (validé par releve.xsd). */
@XmlRootElement(name = "releve")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"etablissement", "formation", "etudiant", "matieres", "resultat"})
public class Releve {

    @XmlAttribute(required = true)
    private String anneeUniversitaire;

    @XmlAttribute(required = true)
    private String dateEdition;

    @XmlElement(required = true)
    private String etablissement;

    @XmlElement(required = true)
    private Formation formation;

    @XmlElement(required = true)
    private EtudiantInfo etudiant;

    @XmlElementWrapper(name = "matieres")
    @XmlElement(name = "matiere")
    private List<MatiereNote> matieres = new ArrayList<>();

    @XmlElement(required = true)
    private ResultatInfo resultat;

    public Releve() {
    }

    public String getAnneeUniversitaire() { return anneeUniversitaire; }
    public void setAnneeUniversitaire(String anneeUniversitaire) { this.anneeUniversitaire = anneeUniversitaire; }

    public String getDateEdition() { return dateEdition; }
    public void setDateEdition(String dateEdition) { this.dateEdition = dateEdition; }

    public String getEtablissement() { return etablissement; }
    public void setEtablissement(String etablissement) { this.etablissement = etablissement; }

    public Formation getFormation() { return formation; }
    public void setFormation(Formation formation) { this.formation = formation; }

    public EtudiantInfo getEtudiant() { return etudiant; }
    public void setEtudiant(EtudiantInfo etudiant) { this.etudiant = etudiant; }

    public List<MatiereNote> getMatieres() { return matieres; }
    public void setMatieres(List<MatiereNote> matieres) { this.matieres = matieres; }

    public ResultatInfo getResultat() { return resultat; }
    public void setResultat(ResultatInfo resultat) { this.resultat = resultat; }
}
