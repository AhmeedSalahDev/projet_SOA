package fss.notafss.releves.exception;

import fss.notafss.releves.dto.ErreurDTO;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** ApiException → réponse JSON avec le code de statut HTTP. */
@Provider
public class ApiExceptionMapper implements ExceptionMapper<ApiException> {

    @Override
    public Response toResponse(ApiException e) {
        return reponse(e.getStatus(), e.getMessage());
    }

    static Response reponse(int status, String message) {
        Response.Status s = Response.Status.fromStatusCode(status);
        String erreur = s != null ? s.getReasonPhrase() : (status == 422 ? "Unprocessable Entity" : "Erreur");
        return Response.status(status).type(MediaType.APPLICATION_JSON)
                .entity(new ErreurDTO(status, erreur, message)).build();
    }
}
