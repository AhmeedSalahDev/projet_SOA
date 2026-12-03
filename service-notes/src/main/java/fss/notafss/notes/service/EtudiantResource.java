package fss.notafss.notes.service;

import fss.notafss.notes.dto.CertificatDTO;
import fss.notafss.notes.dto.CertificatRequest;
import fss.notafss.notes.dto.LangueDTO;
import fss.notafss.notes.dto.LangueRequest;
import fss.notafss.notes.dto.NoteDTO;
import fss.notafss.notes.dto.OffreScoreDTO;
import fss.notafss.notes.dto.ProfilDTO;
import fss.notafss.notes.dto.ResultatDTO;
import fss.notafss.notes.metier.ClassementMetier;
import fss.notafss.notes.metier.EtudiantMetier;
import fss.notafss.notes.metier.NoteMetier;
import fss.notafss.notes.metier.ProfilMetier;
import fss.notafss.notes.metier.ResultatMetier;
import fss.notafss.notes.model.Etudiant;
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

/**
 * Ressource REST « étudiants » : /api/etudiants
 * La couche service ne fait que traduire HTTP ↔ appels métier ; la logique est dans la couche métier.
 */
@Path("/etudiants")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EtudiantResource {

    private final EtudiantMetier metier = new EtudiantMetier();
    private final NoteMetier notes = new NoteMetier();
    private final ResultatMetier resultats = new ResultatMetier();
    private final ProfilMetier profils = new ProfilMetier();

    @Context
    private UriInfo uriInfo;

    /** READ : GET /etudiants  (option ?q=texte pour rechercher) */
    @GET
    public List<Etudiant> lister(@QueryParam("q") String q) {
        return metier.lister(q);
    }

    /** READ : GET /etudiants/{id}  → 200 ou 404 */
    @GET
    @Path("{id: \\d+}")
    public Etudiant trouver(@PathParam("id") Long id) {
        return metier.trouver(id);
    }

    /** CREATE : POST /etudiants  → 201 Created + en-tête Location */
    @POST
    public Response creer(Etudiant e) {
        Etudiant cree = metier.creer(e);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(String.valueOf(cree.getId())).build())
                .entity(cree).build();
    }

    /** UPDATE : PUT /etudiants/{id}  → 200, 400, 404 ou 409 */
    @PUT
    @Path("{id: \\d+}")
    public Etudiant modifier(@PathParam("id") Long id, Etudiant e) {
        return metier.modifier(id, e);
    }

    /** DELETE : DELETE /etudiants/{id}  → 204 No Content (ses notes sont supprimées aussi) */
    @DELETE
    @Path("{id: \\d+}")
    public Response supprimer(@PathParam("id") Long id) {
        metier.supprimer(id);
        return Response.noContent().build();
    }

    /** Sous-ressource : GET /etudiants/{id}/notes */
    @GET
    @Path("{id: \\d+}/notes")
    public List<NoteDTO> notes(@PathParam("id") Long id) {
        return notes.notesEtudiant(id);
    }

    /** GET /etudiants/{id}/resultat : appelle le service Calcul (SOAP) via le proxy wsimport */
    @GET
    @Path("{id: \\d+}/resultat")
    public ResultatDTO resultat(@PathParam("id") Long id) {
        return resultats.resultat(id);
    }

    // ------------------------------------------------------------------
    // Employabilité
    // ------------------------------------------------------------------

    /** GET /etudiants/{id}/competences : profil (compétences en %, langues, certificats) */
    @GET
    @Path("{id: \\d+}/competences")
    public ProfilDTO profil(@PathParam("id") Long id) {
        return profils.profil(id);
    }

    @GET
    @Path("{id: \\d+}/langues")
    public List<LangueDTO> langues(@PathParam("id") Long id) {
        return profils.profil(id).getLangues();
    }

    /** POST /etudiants/{id}/langues → 201, 400 (niveau), 404, 409 (langue déjà présente) */
    @POST
    @Path("{id: \\d+}/langues")
    public Response ajouterLangue(@PathParam("id") Long id, LangueRequest r) {
        LangueDTO l = profils.ajouterLangue(id, r);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(l.getLangue()).build()).entity(l).build();
    }

    @DELETE
    @Path("{id: \\d+}/langues/{langue}")
    public Response supprimerLangue(@PathParam("id") Long id, @PathParam("langue") String langue) {
        profils.supprimerLangue(id, langue);
        return Response.noContent().build();
    }

    @GET
    @Path("{id: \\d+}/certificats")
    public List<CertificatDTO> certificats(@PathParam("id") Long id) {
        return profils.profil(id).getCertificats();
    }

    /** POST /etudiants/{id}/certificats → 201, 400, 404, 409 (déjà obtenu) */
    @POST
    @Path("{id: \\d+}/certificats")
    public Response ajouterCertificat(@PathParam("id") Long id, CertificatRequest r) {
        CertificatDTO c = profils.ajouterCertificat(id, r);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(String.valueOf(c.getId())).build())
                .entity(c).build();
    }

    @DELETE
    @Path("{id: \\d+}/certificats/{certId: \\d+}")
    public Response supprimerCertificat(@PathParam("id") Long id, @PathParam("certId") Long certId) {
        profils.supprimerCertificat(id, certId);
        return Response.noContent().build();
    }

    /** GET /etudiants/{id}/offres : toutes les offres avec le score de l'étudiant (SOAP) */
    @GET
    @Path("{id: \\d+}/offres")
    public List<OffreScoreDTO> offres(@PathParam("id") Long id) {
        return new ClassementMetier().offresPourEtudiant(id);
    }
}
