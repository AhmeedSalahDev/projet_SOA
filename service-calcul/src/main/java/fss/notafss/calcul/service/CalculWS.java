package fss.notafss.calcul.service;

import fss.notafss.calcul.exception.CriteresInvalidesException;
import fss.notafss.calcul.exception.NotesInvalidesException;
import fss.notafss.calcul.metier.CalculScore;
import fss.notafss.calcul.metier.CalculMoyenne;
import fss.notafss.calcul.metier.ICalculMoyenne;
import fss.notafss.calcul.model.DemandeScore;
import fss.notafss.calcul.model.LigneNote;
import fss.notafss.calcul.model.ResultatMoyenne;
import fss.notafss.calcul.model.ResultatScore;
import jakarta.jws.WebService;

import java.util.List;

/**
 * Implémentation du service : gère la communication SOAP et délègue le calcul à la couche métier.
 */
@WebService(endpointInterface = "fss.notafss.calcul.service.ICalculWS",
            serviceName = "CalculService",
            portName = "CalculPort",
            targetNamespace = "http://notafss.fss.tn/calcul")
public class CalculWS implements ICalculWS {

    private final ICalculMoyenne metier = new CalculMoyenne();
    private final CalculScore score = new CalculScore();

    @Override
    public ResultatMoyenne calculerMoyenne(List<LigneNote> lignes) throws NotesInvalidesException {
        return metier.calculerMoyenne(lignes);
    }

    @Override
    public String determinerMention(double moyenne) {
        return metier.determinerMention(moyenne);
    }

    @Override
    public ResultatScore calculerScore(DemandeScore demande) throws CriteresInvalidesException {
        return score.calculerScore(demande);
    }
}
