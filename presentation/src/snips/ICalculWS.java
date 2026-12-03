@WebService(name = "ICalculWS", targetNamespace = "http://notafss.fss.tn/calcul")
public interface ICalculWS {

    @WebMethod(operationName = "calculerMoyenne")
    @WebResult(name = "resultat")
    ResultatMoyenne calculerMoyenne(@WebParam(name = "lignes") List<LigneNote> lignes)
            throws NotesInvalidesException;

    @WebMethod(operationName = "determinerMention")
    @WebResult(name = "mention")
    String determinerMention(@WebParam(name = "moyenne") double moyenne);

    /** Employabilité : score d'un étudiant pour une offre de stage ou d'emploi */
    @WebMethod(operationName = "calculerScore")
    @WebResult(name = "resultat")
    ResultatScore calculerScore(@WebParam(name = "demande") DemandeScore demande)
            throws CriteresInvalidesException;
}
