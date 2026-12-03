package fss.notafss.releves.service;

import fss.notafss.releves.dto.XPathReponse;
import fss.notafss.releves.metier.ReleveMetier;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/**
 * Ressource REST « relevés » :
 *   GET /api/releves/{id}                → relevé officiel en XML (JAXB, validé par releve.xsd)
 *   GET /api/releves/{id}/xpath?expr=... → résultat d'une requête XPath (JSON)
 *   GET /api/releves/{id}/requetes       → requêtes XPath prédéfinies et leurs résultats (JSON)
 */
@Path("/releves")
public class ReleveResource {

    private final ReleveMetier metier = new ReleveMetier();

    @GET
    @Path("{id: \\d+}")
    @Produces(MediaType.APPLICATION_XML + ";charset=UTF-8")
    public String releve(@PathParam("id") Long id) {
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
