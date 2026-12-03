package fss.notafss.notes.service;

import fss.notafss.notes.metier.MatiereMetier;
import fss.notafss.notes.model.Matiere;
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

/** Ressource REST « matières » : /api/matieres */
@Path("/matieres")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MatiereResource {

    private final MatiereMetier metier = new MatiereMetier();

    @Context
    private UriInfo uriInfo;

    @GET
    public List<Matiere> lister() {
        return metier.lister();
    }

    @GET
    @Path("{id: \\d+}")
    public Matiere trouver(@PathParam("id") Long id) {
        return metier.trouver(id);
    }

    @POST
    public Response creer(Matiere m) {
        Matiere cree = metier.creer(m);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(String.valueOf(cree.getId())).build())
                .entity(cree).build();
    }

    @PUT
    @Path("{id: \\d+}")
    public Matiere modifier(@PathParam("id") Long id, Matiere m) {
        return metier.modifier(id, m);
    }

    @DELETE
    @Path("{id: \\d+}")
    public Response supprimer(@PathParam("id") Long id) {
        metier.supprimer(id);
        return Response.noContent().build();
    }
}
