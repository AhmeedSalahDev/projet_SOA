package fss.notafss.notes.service;

import fss.notafss.notes.dto.NoteDTO;
import fss.notafss.notes.dto.NoteRequest;
import fss.notafss.notes.metier.NoteMetier;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.util.List;

/** Ressource REST « notes » : /api/notes  (filtre ?etudiantId=) */
@Path("/notes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NoteResource {

    private final NoteMetier metier = new NoteMetier();

    @Context
    private UriInfo uriInfo;

    @GET
    public List<NoteDTO> lister(@QueryParam("etudiantId") Long etudiantId) {
        return metier.lister(etudiantId);
    }

    @GET
    @Path("{id: \\d+}")
    public NoteDTO trouver(@PathParam("id") Long id) {
        return metier.trouver(id);
    }

    @POST
    public Response creer(NoteRequest req) {
        NoteDTO cree = metier.creer(req);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(String.valueOf(cree.getId())).build())
                .entity(cree).build();
    }

    @PUT
    @Path("{id: \\d+}")
    public NoteDTO modifier(@PathParam("id") Long id, NoteRequest req) {
        return metier.modifier(id, req);
    }

    @DELETE
    @Path("{id: \\d+}")
    public Response supprimer(@PathParam("id") Long id) {
        metier.supprimer(id);
        return Response.noContent().build();
    }
}
