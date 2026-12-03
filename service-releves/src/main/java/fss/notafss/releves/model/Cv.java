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

/** CV d'employabilité : racine du document XML produit par JAXB (validé par cv.xsd). */
@XmlRootElement(name = "cv")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"etablissement", "formation", "etudiant", "resultat", "competences", "langues", "certificats"})
public class Cv {

    @XmlAttribute(required = true)
    private String dateEdition;

    @XmlElement(required = true)
    private String etablissement;

    @XmlElement(required = true)
    private Formation formation;

    @XmlElement(required = true)
    private EtudiantInfo etudiant;

    /** Absent si l'étudiant n'a encore aucune note. */
    private ResultatCv resultat;

    @XmlElementWrapper(name = "competences", required = true)
    @XmlElement(name = "competence")
    private List<CompetenceCv> competences = new ArrayList<>();

    @XmlElementWrapper(name = "langues", required = true)
    @XmlElement(name = "langue")
    private List<LangueCv> langues = new ArrayList<>();

    @XmlElementWrapper(name = "certificats", required = true)
    @XmlElement(name = "certificat")
    private List<CertificatCv> certificats = new ArrayList<>();

    public String getDateEdition() { return dateEdition; }
    public void setDateEdition(String dateEdition) { this.dateEdition = dateEdition; }
    public String getEtablissement() { return etablissement; }
    public void setEtablissement(String etablissement) { this.etablissement = etablissement; }
    public Formation getFormation() { return formation; }
    public void setFormation(Formation formation) { this.formation = formation; }
    public EtudiantInfo getEtudiant() { return etudiant; }
    public void setEtudiant(EtudiantInfo etudiant) { this.etudiant = etudiant; }
    public ResultatCv getResultat() { return resultat; }
    public void setResultat(ResultatCv resultat) { this.resultat = resultat; }
    public List<CompetenceCv> getCompetences() { return competences; }
    public List<LangueCv> getLangues() { return langues; }
    public List<CertificatCv> getCertificats() { return certificats; }
}
