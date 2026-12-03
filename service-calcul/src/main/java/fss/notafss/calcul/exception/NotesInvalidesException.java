package fss.notafss.calcul.exception;

import jakarta.xml.ws.WebFault;

/**
 * Erreur métier déclarée dans le contrat : elle apparaît dans le WSDL comme un &lt;fault&gt;
 * et le client la reçoit sous forme de SOAP Fault (au lieu d'une erreur technique).
 */
@WebFault(name = "NotesInvalides", targetNamespace = "http://notafss.fss.tn/calcul")
public class NotesInvalidesException extends Exception {

    public NotesInvalidesException(String message) {
        super(message);
    }
}
