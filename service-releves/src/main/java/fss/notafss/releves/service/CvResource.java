package fss.notafss.releves.service;

import fss.notafss.releves.dto.XPathReponse;
import fss.notafss.releves.metier.CvMetier;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/**
 * Ressource REST « CV » :
 *   GET /api/cv/{id}                → CV d'employabilité en XML (JAXB, validé par cv.xsd)
 *   GET /api/cv/{id}/xpath?expr=... → requête XPath libre (JSON)
 *   GET /api/cv/{id}/requetes       → requêtes XPath prédéfinies et leurs résultats (JSON)
 */
@Path("/cv")
public class CvResource {

    private final CvMetier metier = new CvMetier();

    @GET
    @Path("{id: \\d+}")
    @Produces(MediaType.APPLICATION_XML + ";charset=UTF-8")
    public String cv(@PathParam("id") Long id) {
        return metier.xml(id);
    }

    @GET
    @Path("{id: \\d+}/xpath")
    @Produces(MediaType.APPLICATION_JSON)
    public XPathReponse xpath(@PathParam("id") Long id, @QueryParam("expr") String expr) {
        return metier.requete(id, expr);
    }

    @GET
    @Path("{id: \\d+}/requetes")
    @Produces(MediaType.APPLICATION_JSON)
    public List<XPathReponse> requetes(@PathParam("id") Long id) {
        return metier.requetesPredefinies(id);
    }
}
