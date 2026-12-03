package fss.notafss.notes.exception;

import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Dernier filet de sécurité : JSON illisible → 400, violation d'une contrainte de la base → 409,
 * base inaccessible ou autre erreur → 500, toujours avec un message JSON.
 */
@Provider
public class GeneriqueExceptionMapper implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(Exception e) {
        if (e instanceof ProcessingException || e.getClass().getName().startsWith("jakarta.json")) {
            return ApiExceptionMapper.reponse(400, "Corps JSON illisible : " + e.getMessage());
        }
        Throwable t = e;
        while (t != null) {
            String nom = t.getClass().getSimpleName();
            if (nom.contains("ConstraintViolation") || nom.contains("SQLIntegrityConstraint")) {
                return ApiExceptionMapper.reponse(409, "Opération refusée par une contrainte de la base de données.");
            }
            t = t.getCause();
        }
        if (e instanceof PersistenceException) {
            return ApiExceptionMapper.reponse(500, "Erreur de base de données : MySQL est-il démarré et le script database/notafss.sql a-t-il été exécuté ?");
        }
        e.printStackTrace();
        return ApiExceptionMapper.reponse(500, "Erreur interne : " + e.getMessage());
    }
}
