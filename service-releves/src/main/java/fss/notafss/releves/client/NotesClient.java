package fss.notafss.releves.client;

import fss.notafss.releves.dto.ProfilNotes;
import fss.notafss.releves.dto.ResultatNotes;
import fss.notafss.releves.exception.ApiException;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

/**
 * Client REST (API client JAX-RS) du service Notes.
 * Le service Relevés n'accède jamais à la base : il demande les données au service propriétaire.
 */
public class NotesClient implements SourceResultats, SourceProfil {

    private static final String NOTES_URL = System.getenv().getOrDefault("NOTES_URL",
            "http://localhost:8080/notafss-notes");
    private static final Client CLIENT = ClientBuilder.newClient();

    @Override
    public ResultatNotes resultat(Long etudiantId) {
        return lire("api/etudiants/{id}/resultat", etudiantId, ResultatNotes.class);
    }

    /** Profil d'employabilité : GET /api/etudiants/{id}/competences. */
    @Override
    public ProfilNotes profil(Long etudiantId) {
        return lire("api/etudiants/{id}/competences", etudiantId, ProfilNotes.class);
    }

    private <T> T lire(String chemin, Long etudiantId, Class<T> type) {
        Response r;
        try {
            r = CLIENT.target(NOTES_URL).path(chemin)
                    .resolveTemplate("id", etudiantId)
                    .request(MediaType.APPLICATION_JSON)
                    .get();
        } catch (ProcessingException e) {
            throw new ApiException(503, "Service Notes indisponible (" + NOTES_URL + ").");
        }
        try {
            String corps = r.readEntity(String.class);
            if (r.getStatus() != 200) {
                // On relaie le statut et le message d'erreur du service Notes (404, 422, 503...)
                throw new ApiException(r.getStatus(), messageErreur(corps));
            }
            try (Jsonb jsonb = JsonbBuilder.create()) {
                return jsonb.fromJson(corps, type);
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(502, "Réponse illisible du service Notes : " + e.getMessage());
        } finally {
            r.close();
        }
    }

    @SuppressWarnings("unchecked")
    private static String messageErreur(String corps) {
        try (Jsonb jsonb = JsonbBuilder.create()) {
            Map<String, Object> m = jsonb.fromJson(corps, Map.class);
            Object msg = m.get("message");
            return msg != null ? msg.toString() : corps;
        } catch (Exception e) {
            return corps;
        }
    }
}
