package fss.notafss.notes.exception;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** Erreurs levées par Jersey lui-même (URI inconnue 404, verbe non autorisé 405, format 415...) en JSON. */
@Provider
public class WebExceptionMapper implements ExceptionMapper<WebApplicationException> {

    @Override
    public Response toResponse(WebApplicationException e) {
        int status = e.getResponse() != null ? e.getResponse().getStatus() : 500;
        String message = switch (status) {
            case 400 -> "Requête invalide : vérifiez le corps JSON.";
            case 404 -> "Ressource introuvable.";
            case 405 -> "Méthode HTTP non autorisée sur cette ressource.";
            case 415 -> "Format non supporté : envoyez du JSON (Content-Type: application/json).";
            default -> e.getMessage();
        };
        return ApiExceptionMapper.reponse(status, message);
    }
}
