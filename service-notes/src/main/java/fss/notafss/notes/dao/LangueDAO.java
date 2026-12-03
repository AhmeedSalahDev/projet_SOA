package fss.notafss.notes.dao;

import fss.notafss.notes.model.LangueEtudiant;

import java.util.List;

/** DAO des langues parlées par les étudiants. */
public class LangueDAO {

    public List<LangueEtudiant> findByEtudiant(Long etudiantId) {
        return JpaUtil.lire(em -> em.createQuery(
                        "SELECT l FROM LangueEtudiant l WHERE l.etudiant.id = :id ORDER BY l.langue", LangueEtudiant.class)
                .setParameter("id", etudiantId).getResultList());
    }

    public void save(LangueEtudiant l) {
        JpaUtil.transaction(em -> { em.persist(l); return null; });
    }

    /** Supprime la langue (casse ignorée) ; faux si l'étudiant ne la parle pas. */
    public boolean delete(Long etudiantId, String langue) {
        return JpaUtil.transaction(em -> em.createQuery(
                        "DELETE FROM LangueEtudiant l WHERE l.etudiant.id = :id AND LOWER(l.langue) = LOWER(:lg)")
                .setParameter("id", etudiantId).setParameter("lg", langue.trim()).executeUpdate() > 0);
    }
}
