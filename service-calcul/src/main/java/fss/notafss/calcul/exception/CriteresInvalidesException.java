package fss.notafss.calcul.exception;

import jakarta.xml.ws.WebFault;

/**
 * Critères d'offre refusés (poids, pourcentages, type ou niveau invalides).
 * Déclarée dans le WSDL : le client la reçoit sous forme de SOAP Fault « CriteresInvalides ».
 */
@WebFault(name = "CriteresInvalides", targetNamespace = "http://notafss.fss.tn/calcul")
public class CriteresInvalidesException extends Exception {

    public CriteresInvalidesException(String message) {
        super(message);
    }
}
