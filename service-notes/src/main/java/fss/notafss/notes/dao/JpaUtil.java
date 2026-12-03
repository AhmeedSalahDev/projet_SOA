package fss.notafss.notes.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Fabrique unique d'EntityManager (unité de persistance "NotaFSSPU").
 * Les identifiants MySQL peuvent être surchargés par DB_URL, DB_USER, DB_PASS.
 */
public final class JpaUtil {

    private static EntityManagerFactory emf;

    private JpaUtil() {
    }

    private static synchronized EntityManagerFactory emf() {
        if (emf == null) {
            Map<String, Object> props = new HashMap<>();
            surcharge(props, "DB_URL", "jakarta.persistence.jdbc.url");
            surcharge(props, "DB_USER", "jakarta.persistence.jdbc.user");
            surcharge(props, "DB_PASS", "jakarta.persistence.jdbc.password");
            emf = Persistence.createEntityManagerFactory("NotaFSSPU", props);
        }
        return emf;
    }

    private static void surcharge(Map<String, Object> props, String env, String cle) {
        String v = System.getenv(env);
        if (v != null) props.put(cle, v);
    }

    /** Lecture simple (sans transaction). */
    public static <T> T lire(Function<EntityManager, T> travail) {
        EntityManager em = emf().createEntityManager();
        try {
            return travail.apply(em);
        } finally {
            em.close();
        }
    }

    /** Écriture dans une transaction : begin, travail, commit (rollback en cas d'erreur). */
    public static <T> T transaction(Function<EntityManager, T> travail) {
        EntityManager em = emf().createEntityManager();
        try {
            em.getTransaction().begin();
            T resultat = travail.apply(em);
            em.getTransaction().commit();
            return resultat;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static synchronized void fermer() {
        if (emf != null && emf.isOpen()) emf.close();
    }
}
