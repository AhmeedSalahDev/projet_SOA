package fss.notafss.notes.service;

import fss.notafss.notes.dto.ClassementDTO;
import fss.notafss.notes.dto.OffreDTO;
import fss.notafss.notes.dto.OffreRequest;
import fss.notafss.notes.metier.ClassementMetier;
import fss.notafss.notes.metier.OffreMetier;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.util.List;

/** Ressource REST « offres » : /api/offres (stages et emplois) et leur classement. */
@Path("/offres")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OffreResource {

    private final OffreMetier metier = new OffreMetier();

    @Context
    private UriInfo uriInfo;

    /** READ : GET /offres */
    @GET
    public List<OffreDTO> lister() {
        return metier.lister();
    }

    /** READ : GET /offres/{id} → 200 ou 404 */
    @GET
    @Path("{id: \\d+}")
    public OffreDTO trouver(@PathParam("id") Long id) {
        return metier.trouver(id);
    }

    /** CREATE : POST /offres → 201 + Location, 400, 409 (référence), 422 (poids ≠ 100) */
    @POST
    public Response creer(OffreRequest r) {
        OffreDTO o = metier.creer(r);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(String.valueOf(o.getId())).build())
                .entity(o).build();
    }

    /** UPDATE : PUT /offres/{id} (les critères sont remplacés) */
    @PUT
    @Path("{id: \\d+}")
    public OffreDTO modifier(@PathParam("id") Long id, OffreRequest r) {
        return metier.modifier(id, r);
    }

    /** DELETE : DELETE /offres/{id} → 204 */
    @DELETE
    @Path("{id: \\d+}")
    public Response supprimer(@PathParam("id") Long id) {
        metier.supprimer(id);
        return Response.noContent().build();
    }

    /** GET /offres/{id}/classement : un appel SOAP calculerScore par étudiant, puis tri et places */
    @GET
    @Path("{id: \\d+}/classement")
    public ClassementDTO classement(@PathParam("id") Long id) {
        return new ClassementMetier().classement(id);
    }
}
