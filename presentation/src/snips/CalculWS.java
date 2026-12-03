@WebService(endpointInterface = "fss.notafss.calcul.service.ICalculWS",
            serviceName = "CalculService", portName = "CalculPort",
            targetNamespace = "http://notafss.fss.tn/calcul")
public class CalculWS implements ICalculWS {

    private final ICalculMoyenne metier = new CalculMoyenne();   // délégation

    public ResultatMoyenne calculerMoyenne(List<LigneNote> lignes)
            throws NotesInvalidesException {
        return metier.calculerMoyenne(lignes);
    }
}

// serveur.ServeurJWS
Endpoint.publish("http://localhost:8081/NotaFSS/CalculService", new CalculWS());
