package fss.notafss.calcul.serveur;

import fss.notafss.calcul.service.CalculWS;
import jakarta.xml.ws.Endpoint;

/**
 * Publication du service SOAP avec le serveur HTTP intégré de Jakarta XML Web Services.
 */
public class ServeurJWS {

    public static final String URL = "http://localhost:8081/NotaFSS/CalculService";

    public static void main(String[] args) {
        Endpoint endpoint = Endpoint.publish(URL, new CalculWS());
        System.out.println("Service Calcul (SOAP) publié : " + endpoint.isPublished());
        System.out.println("Contrat WSDL : " + URL + "?wsdl");
        System.out.println("Schéma XSD   : " + URL + "?xsd=1");
        System.out.println("Laisser cette fenêtre ouverte (Ctrl+C pour arrêter).");
    }
}
