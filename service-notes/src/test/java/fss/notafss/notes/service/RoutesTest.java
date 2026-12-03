package fss.notafss.notes.service;

import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Vérifie que les routes REST de l'employabilité (spec §7) sont déclarées. */
class RoutesTest {

    static final List<Class<?>> RESSOURCES = List.of(EtudiantResource.class, CompetenceResource.class,
            CertificatResource.class, OffreResource.class);

    static String verbe(Method m) {
        if (m.isAnnotationPresent(GET.class)) return "GET";
        if (m.isAnnotationPresent(POST.class)) return "POST";
        if (m.isAnnotationPresent(PUT.class)) return "PUT";
        if (m.isAnnotationPresent(DELETE.class)) return "DELETE";
        return null;
    }

    static Set<String> routes() {
        Set<String> r = new HashSet<>();
        for (Class<?> c : RESSOURCES) {
            String base = c.getAnnotation(Path.class).value();
            for (Method m : c.getDeclaredMethods()) {
                String v = verbe(m);
                if (v == null) continue;
                Path p = m.getAnnotation(Path.class);
                r.add(v + " " + base + (p == null ? "" : "/" + p.value()));
            }
        }
        return r;
    }

    @Test
    void routesEmployabilite_declarees() {
        String id = "{id: \\d+}";
        List<String> attendues = List.of(
                "GET /competences",
                "GET /etudiants/" + id + "/competences",
                "GET /etudiants/" + id + "/langues",
                "POST /etudiants/" + id + "/langues",
                "DELETE /etudiants/" + id + "/langues/{langue}",
                "GET /etudiants/" + id + "/certificats",
                "POST /etudiants/" + id + "/certificats",
                "DELETE /etudiants/" + id + "/certificats/{certId: \\d+}",
                "GET /certificats",
                "GET /offres",
                "GET /offres/" + id,
                "POST /offres",
                "PUT /offres/" + id,
                "DELETE /offres/" + id,
                "GET /offres/" + id + "/classement",
                "GET /etudiants/" + id + "/offres");
        Set<String> r = routes();
        for (String a : attendues) assertTrue(r.contains(a), "route absente : " + a + " (trouvées : " + r + ")");
        for (Class<?> c : RESSOURCES) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.isAnnotationPresent(POST.class)) assertEquals(Response.class, m.getReturnType());
            }
        }
    }
}
