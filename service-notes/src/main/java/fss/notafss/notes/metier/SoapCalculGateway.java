package fss.notafss.notes.metier;

import fss.notafss.client.calcul.proxy.CalculService;
import fss.notafss.client.calcul.proxy.CritereScore;
import fss.notafss.client.calcul.proxy.DemandeScore;
import fss.notafss.client.calcul.proxy.DetailCritere;
import fss.notafss.client.calcul.proxy.ICalculWS;
import fss.notafss.client.calcul.proxy.LigneNote;
import fss.notafss.client.calcul.proxy.ResultatMoyenne;
import fss.notafss.client.calcul.proxy.ResultatScore;
import fss.notafss.notes.dto.CritereScoreDTO;
import fss.notafss.notes.dto.DemandeScoreDTO;
import fss.notafss.notes.dto.DetailCritereDTO;
import fss.notafss.notes.dto.LigneResultatDTO;
import fss.notafss.notes.dto.ResultatDTO;
import fss.notafss.notes.dto.ScoreDTO;
import fss.notafss.notes.exception.ApiException;
import fss.notafss.notes.model.Etudiant;
import fss.notafss.notes.model.Note;
import jakarta.xml.ws.soap.SOAPFaultException;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/**
 * Consommation du service SOAP Calcul via le proxy (stub) généré à partir du WSDL.
 * Le proxy transforme l'appel Java en requête SOAP et la réponse XML en objet Java (JAXB).
 */
public class SoapCalculGateway implements CalculGateway, ScoreGateway {

    private static final String WSDL_PAR_DEFAUT = System.getenv().getOrDefault("CALCUL_WSDL",
            "http://localhost:8081/NotaFSS/CalculService?wsdl");
    private static final String PAQUET_PROXY = "fss.notafss.client.calcul.proxy";

    private final String wsdl;

    public SoapCalculGateway() {
        this(WSDL_PAR_DEFAUT);
    }

    SoapCalculGateway(String wsdl) {
        this.wsdl = wsdl;
    }

    private ICalculWS proxy() throws Exception {
        return new CalculService(URI.create(wsdl).toURL()).getCalculPort();
    }

    private static boolean estFaute(Exception e) {
        return e instanceof SOAPFaultException || e.getClass().getPackageName().equals(PAQUET_PROXY);
    }

    @Override
    public ResultatDTO calculer(Etudiant etudiant, List<Note> notes) {
        List<LigneNote> lignes = new ArrayList<>();
        for (Note n : notes) {
            LigneNote l = new LigneNote();
            l.setMatiere(n.getMatiere().getCode());
            l.setCoefficient(n.getMatiere().getCoefficient());
            l.setNote(n.getValeur());
            lignes.add(l);
        }
        ResultatMoyenne r;
        try {
            r = proxy().calculerMoyenne(lignes);
        } catch (Exception e) {
            if (estFaute(e)) {
                // SOAP Fault déclarée dans le WSDL (NotesInvalides) : données refusées par le service Calcul
                throw new ApiException(422, "Le service Calcul a refusé les notes : " + e.getMessage());
            }
            throw new ApiException(503, "Service Calcul indisponible (" + wsdl + ") : " + e.getMessage());
        }

        ResultatDTO dto = new ResultatDTO();
        dto.setEtudiantId(etudiant.getId());
        dto.setMatricule(etudiant.getMatricule());
        dto.setNom(etudiant.getNom());
        dto.setPrenom(etudiant.getPrenom());
        for (Note n : notes) {
            dto.getLignes().add(new LigneResultatDTO(n.getMatiere().getCode(), n.getMatiere().getNom(),
                    n.getMatiere().getCoefficient(), n.getValeur()));
        }
        dto.setMoyenne(r.getMoyenne());
        dto.setMention(r.getMention());
        dto.setDecision(r.getDecision());
        return dto;
    }

    /** Score d'un étudiant pour une offre : appel de l'opération SOAP calculerScore. */
    @Override
    public ScoreDTO calculerScore(DemandeScoreDTO demande) {
        try {
            return depuisProxy(proxy().calculerScore(versProxy(demande)));
        } catch (Exception e) {
            if (estFaute(e)) {
                // SOAP Fault CriteresInvalides déclarée dans le WSDL
                throw new ApiException(422, "Le service Calcul a refusé les critères : " + e.getMessage());
            }
            throw new ApiException(503, "Service Calcul indisponible (" + wsdl + ") : " + e.getMessage());
        }
    }

    static DemandeScore versProxy(DemandeScoreDTO d) {
        DemandeScore p = new DemandeScore();
        p.setTypeOffre(d.getTypeOffre());
        p.setNiveauRequis(d.getNiveauRequis());
        p.setNiveauEtudiant(d.getNiveauEtudiant());
        for (CritereScoreDTO c : d.getCriteres()) {
            CritereScore pc = new CritereScore();
            pc.setCompetence(c.getCompetence());
            pc.setPoids(c.getPoids());
            pc.setPourcentage(c.getPourcentage());
            pc.setTransversale(c.isTransversale());
            p.getCritere().add(pc);
        }
        p.getBonus().addAll(d.getBonusObtenus());
        return p;
    }

    static ScoreDTO depuisProxy(ResultatScore r) {
        ScoreDTO s = new ScoreDTO();
        s.setScore(r.getScore());
        s.setBase(r.getBase());
        s.setBonus(r.getBonus());
        s.setIncomplet(r.isIncomplet());
        s.setElimine(r.isElimine());
        s.setMotif(r.getMotif());
        for (DetailCritere dc : r.getDetail()) {
            DetailCritereDTO d = new DetailCritereDTO();
            d.setCompetence(dc.getCompetence());
            d.setPoids(dc.getPoids());
            d.setPoidsEffectif(dc.getPoidsEffectif());
            d.setPourcentage(dc.getPourcentage());
            d.setContribution(dc.getContribution());
            d.setRetire(dc.isRetire());
            s.getDetails().add(d);
        }
        return s;
    }
}
