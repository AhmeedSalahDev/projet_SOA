package fss.notafss.releves.metier;

import fss.notafss.releves.client.NotesClient;
import fss.notafss.releves.client.SourceProfil;
import fss.notafss.releves.client.SourceResultats;
import fss.notafss.releves.dto.CertificatNotes;
import fss.notafss.releves.dto.CompetenceNotes;
import fss.notafss.releves.dto.LangueNotes;
import fss.notafss.releves.dto.ProfilNotes;
import fss.notafss.releves.dto.ResultatNotes;
import fss.notafss.releves.dto.XPathReponse;
import fss.notafss.releves.exception.ApiException;
import fss.notafss.releves.model.CertificatCv;
import fss.notafss.releves.model.CompetenceCv;
import fss.notafss.releves.model.Cv;
import fss.notafss.releves.model.EtudiantInfo;
import fss.notafss.releves.model.LangueCv;
import fss.notafss.releves.model.ResultatCv;
import org.w3c.dom.Document;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Construit le CV d'employabilité d'un étudiant (XML JAXB validé par cv.xsd) et l'interroge en XPath. */
public class CvMetier {

    /** Requêtes XPath prêtes à l'emploi sur le CV. */
    public static final String[][] REQUETES_CV = {
            {"Compétences ≥ 80 %", "//competence[pourcentage >= 80]/@code"},
            {"Niveau d'anglais", "//langue[. = 'Anglais']/@niveau"},
            {"Nombre de certificats", "count(//certificat)"},
            {"Meilleure compétence", "//competence[pourcentage and not(pourcentage < //competence/pourcentage)]/nom"},
            {"Compétences non évaluées", "//competence[@evaluee = 'false']/nom"},
            {"Langues de niveau B2 ou plus", "//langue[@niveau = 'B2' or starts-with(@niveau, 'C')]"}
    };

    private final SourceResultats resultats;
    private final SourceProfil profils;
    private final XPathService xpath = new XPathService();

    public CvMetier() {
        NotesClient c = new NotesClient();
        this.resultats = c;
        this.profils = c;
    }

    public CvMetier(SourceResultats resultats, SourceProfil profils) {
        this.resultats = resultats;
        this.profils = profils;
    }

    public Cv construire(Long etudiantId, LocalDate date) {
        ProfilNotes p = profils.profil(etudiantId);
        Cv cv = new Cv();
        cv.setDateEdition(date.toString());
        cv.setEtablissement(ReleveMetier.ETABLISSEMENT);
        cv.setFormation(ReleveMetier.FORMATION);
        cv.setEtudiant(new EtudiantInfo(p.getEtudiantId(), p.getMatricule(), p.getNom(), p.getPrenom()));
        try {
            ResultatNotes r = resultats.resultat(etudiantId);
            cv.setResultat(new ResultatCv(ReleveMetier.arrondi(r.getMoyenne()), r.getMention()));
        } catch (ApiException e) {
            if (e.getStatus() != 404) throw e; // pas encore de notes : CV sans résultat
        }
        for (CompetenceNotes c : p.getCompetences()) {
            cv.getCompetences().add(new CompetenceCv(c.getCode(), c.getNom(), c.isTransversale(),
                    c.getPourcentage() == null ? null : arrondi1(c.getPourcentage())));
        }
        for (LangueNotes l : p.getLangues()) cv.getLangues().add(new LangueCv(l.getLangue(), l.getNiveau()));
        for (CertificatNotes c : p.getCertificats()) {
            cv.getCertificats().add(new CertificatCv(c.getCode(), c.getNom(), c.getOrganisme(), c.getAnnee()));
        }
        return cv;
    }

    /** Le XSD impose une décimale au plus pour un pourcentage. */
    static double arrondi1(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    public String xml(Long etudiantId) {
        return XmlCv.versXml(construire(etudiantId, LocalDate.now()));
    }

    public XPathReponse requete(Long etudiantId, String expression) {
        Document doc = XmlCv.versDocument(xml(etudiantId));
        return new XPathReponse(null, expression, xpath.evaluer(doc, expression));
    }

    public List<XPathReponse> requetesPredefinies(Long etudiantId) {
        Document doc = XmlCv.versDocument(xml(etudiantId));
        List<XPathReponse> liste = new ArrayList<>();
        for (String[] q : REQUETES_CV) liste.add(new XPathReponse(q[0], q[1], xpath.evaluer(doc, q[1])));
        return liste;
    }
}
