package fss.notafss.releves.metier;

import fss.notafss.releves.client.NotesClient;
import fss.notafss.releves.client.SourceResultats;
import fss.notafss.releves.dto.LigneNotes;
import fss.notafss.releves.dto.ResultatNotes;
import fss.notafss.releves.dto.XPathReponse;
import fss.notafss.releves.model.EtudiantInfo;
import fss.notafss.releves.model.Formation;
import fss.notafss.releves.model.MatiereNote;
import fss.notafss.releves.model.Releve;
import fss.notafss.releves.model.ResultatInfo;
import org.w3c.dom.Document;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Construit le relevé officiel d'un étudiant, le produit en XML (JAXB + XSD) et l'interroge en XPath. */
public class ReleveMetier {

    public static final String ETABLISSEMENT = "Faculté des Sciences de Sfax";
    public static final Formation FORMATION = new Formation("LSI3", "Licence en Sciences de l'Informatique");

    /** Requêtes XPath prêtes à l'emploi (onglet « Relevé XML » de l'IHM). */
    public static final String[][] REQUETES = {
            {"Nom complet de l'étudiant", "concat(/releve/etudiant/prenom, ' ', /releve/etudiant/nom)"},
            {"Matières validées (code)", "//matiere[note >= 10]/@code"},
            {"Matières non validées", "//matiere[statut = 'Non validée']/nom"},
            {"Meilleure matière", "//matiere[not(note < //matiere/note)]/nom"},
            {"Nombre de matières", "count(//matiere)"},
            {"Somme des coefficients", "sum(//matiere/@coefficient)"},
            {"Mention et décision", "concat(//resultat/mention, ' – ', //resultat/decision)"}
    };

    private final SourceResultats source;
    private final XPathService xpath = new XPathService();

    public ReleveMetier() {
        this(new NotesClient());
    }

    public ReleveMetier(SourceResultats source) {
        this.source = source;
    }

    /** Année universitaire : de septembre à août (ex. 2026-2027). */
    public static String anneeUniversitaire(LocalDate date) {
        int debut = date.getMonthValue() >= 9 ? date.getYear() : date.getYear() - 1;
        return debut + "-" + (debut + 1);
    }

    public Releve construire(Long etudiantId, LocalDate date) {
        ResultatNotes r = source.resultat(etudiantId);
        Releve rel = new Releve();
        rel.setAnneeUniversitaire(anneeUniversitaire(date));
        rel.setDateEdition(date.toString());
        rel.setEtablissement(ETABLISSEMENT);
        rel.setFormation(FORMATION);
        rel.setEtudiant(new EtudiantInfo(r.getEtudiantId(), r.getMatricule(), r.getNom(), r.getPrenom()));
        double totalCoef = 0;
        List<MatiereNote> matieres = new ArrayList<>();
        for (LigneNotes l : r.getLignes()) {
            matieres.add(new MatiereNote(l.getCode(), l.getCoefficient(), l.getMatiere(), arrondi(l.getNote()),
                    l.getNote() >= 10 ? "Validée" : "Non validée"));
            totalCoef += l.getCoefficient();
        }
        rel.setMatieres(matieres);
        rel.setResultat(new ResultatInfo(arrondi(r.getMoyenne()), r.getMention(), r.getDecision(), totalCoef));
        return rel;
    }

    /** Le XSD impose au plus 2 décimales (fractionDigits). */
    static double arrondi(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    /** XML du relevé (JAXB), validé par releve.xsd. */
    public String xml(Long etudiantId) {
        return XmlReleve.versXml(construire(etudiantId, LocalDate.now()));
    }

    public XPathReponse requete(Long etudiantId, String expression) {
        Document doc = XmlReleve.versDocument(xml(etudiantId));
        return new XPathReponse(null, expression, xpath.evaluer(doc, expression));
    }

    public List<XPathReponse> requetesPredefinies(Long etudiantId) {
        Document doc = XmlReleve.versDocument(xml(etudiantId));
        List<XPathReponse> liste = new ArrayList<>();
        for (String[] q : REQUETES) {
            liste.add(new XPathReponse(q[0], q[1], xpath.evaluer(doc, q[1])));
        }
        return liste;
    }
}
