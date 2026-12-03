package fss.notafss.notes.service;

import fss.notafss.notes.dto.CertificatDTO;
import fss.notafss.notes.metier.ProfilMetier;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/** Ressource REST « certificats » : /api/certificats (référentiel). */
@Path("/certificats")
@Produces(MediaType.APPLICATION_JSON)
public class CertificatResource {

    private final ProfilMetier metier = new ProfilMetier();

    /** READ : GET /certificats */
    @GET
    public List<CertificatDTO> lister() {
        return metier.certificats();
    }
}
