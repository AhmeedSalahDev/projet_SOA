package fss.notafss.releves.exception;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** Erreurs de Jersey (URI inconnue, méthode non autorisée...) au format JSON. */
@Provider
public class WebExceptionMapper implements ExceptionMapper<WebApplicationException> {

    @Override
    public Response toResponse(WebApplicationException e) {
        int status = e.getResponse() != null ? e.getResponse().getStatus() : 500;
        String message = status == 404 ? "Ressource introuvable." : e.getMessage();
        return ApiExceptionMapper.reponse(status, message);
    }
}
