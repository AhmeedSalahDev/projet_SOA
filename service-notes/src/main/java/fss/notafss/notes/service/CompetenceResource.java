package fss.notafss.notes.service;

import fss.notafss.notes.dto.CompetenceDTO;
import fss.notafss.notes.metier.ProfilMetier;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/** Ressource REST « compétences » : /api/competences (référentiel et matières rattachées). */
@Path("/competences")
@Produces(MediaType.APPLICATION_JSON)
public class CompetenceResource {

    private final ProfilMetier metier = new ProfilMetier();

    /** READ : GET /competences */
    @GET
    public List<CompetenceDTO> lister() {
        return metier.competences();
    }
}
