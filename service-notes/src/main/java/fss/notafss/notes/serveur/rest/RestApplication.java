package fss.notafss.notes.serveur.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Active Jersey (JAX-RS) sans web.xml : toutes les ressources sont publiées sous /api.
 * URL de base : http://localhost:8080/notafss-notes/api
 */
@ApplicationPath("/api")
public class RestApplication extends Application {
}
