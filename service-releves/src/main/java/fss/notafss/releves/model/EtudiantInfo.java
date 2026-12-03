package fss.notafss.releves.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/** &lt;etudiant id=".." matricule=".."&gt;&lt;nom/&gt;&lt;prenom/&gt;&lt;/etudiant&gt; */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"nom", "prenom"})
public class EtudiantInfo {

    @XmlAttribute(required = true)
    private Long id;

    @XmlAttribute(required = true)
    private String matricule;

    @XmlElement(required = true)
    private String nom;

    @XmlElement(required = true)
    private String prenom;

    public EtudiantInfo() {
    }

    public EtudiantInfo(Long id, String matricule, String nom, String prenom) {
        this.id = id;
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
    }

    public Long getId() { return id; }
    public String getMatricule() { return matricule; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
}
