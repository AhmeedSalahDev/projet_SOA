package fss.notafss.calcul.service;

import fss.notafss.calcul.exception.CriteresInvalidesException;
import fss.notafss.calcul.exception.NotesInvalidesException;
import fss.notafss.calcul.model.DemandeScore;
import fss.notafss.calcul.model.LigneNote;
import fss.notafss.calcul.model.ResultatMoyenne;
import fss.notafss.calcul.model.ResultatScore;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

import java.util.List;

/**
 * Contrat du service web SOAP (devient le portType "ICalculWS" du WSDL).
 */
@WebService(name = "ICalculWS", targetNamespace = "http://notafss.fss.tn/calcul")
public interface ICalculWS {

    @WebMethod(operationName = "calculerMoyenne")
    @WebResult(name = "resultat")
    ResultatMoyenne calculerMoyenne(@WebParam(name = "lignes") List<LigneNote> lignes)
            throws NotesInvalidesException;

    @WebMethod(operationName = "determinerMention")
    @WebResult(name = "mention")
    String determinerMention(@WebParam(name = "moyenne") double moyenne);

    /** Score d'un étudiant pour une offre de stage ou d'emploi (employabilité). */
    @WebMethod(operationName = "calculerScore")
    @WebResult(name = "resultat")
    ResultatScore calculerScore(@WebParam(name = "demande") DemandeScore demande)
            throws CriteresInvalidesException;
}
