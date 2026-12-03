@Path("/etudiants")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EtudiantResource {

    @GET                                    // READ  → 200
    public List<Etudiant> lister(@QueryParam("q") String q) { return metier.lister(q); }

    @POST                                   // CREATE → 201 + Location
    public Response creer(Etudiant e) {
        Etudiant cree = metier.creer(e);
        return Response.created(uriInfo.getAbsolutePathBuilder()
                .path(String.valueOf(cree.getId())).build()).entity(cree).build();
    }

    @DELETE @Path("{id: \\d+}")             // DELETE → 204 No Content
    public Response supprimer(@PathParam("id") Long id) {
        metier.supprimer(id);
        return Response.noContent().build();
    }

    @GET @Path("{id: \\d+}/resultat")      // REST → SOAP (proxy wsimport)
    public ResultatDTO resultat(@PathParam("id") Long id) { return resultats.resultat(id); }
}
