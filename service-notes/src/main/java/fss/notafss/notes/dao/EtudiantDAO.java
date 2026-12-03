package fss.notafss.notes.dao;

import fss.notafss.notes.model.Etudiant;

import java.util.List;

/** DAO des étudiants : CREATE = persist, READ = find / requête, UPDATE = merge, DELETE = remove. */
public class EtudiantDAO {

    public void save(Etudiant e) {
        JpaUtil.transaction(em -> { em.persist(e); return null; });
    }

    public Etudiant findById(Long id) {
        return JpaUtil.lire(em -> em.find(Etudiant.class, id));
    }

    public List<Etudiant> findAll() {
        return JpaUtil.lire(em -> em.createQuery("SELECT e FROM Etudiant e ORDER BY e.nom, e.prenom", Etudiant.class)
                .getResultList());
    }

    /** Recherche par nom, prénom ou matricule (paramètre ?q=). */
    public List<Etudiant> rechercher(String q) {
        return JpaUtil.lire(em -> em.createQuery(
                        "SELECT e FROM Etudiant e WHERE LOWER(e.nom) LIKE :q OR LOWER(e.prenom) LIKE :q "
                                + "OR e.matricule LIKE :q ORDER BY e.nom, e.prenom", Etudiant.class)
                .setParameter("q", "%" + q.toLowerCase() + "%")
                .getResultList());
    }

    public Etudiant findByEmail(String email) {
        return JpaUtil.lire(em -> em.createQuery("SELECT e FROM Etudiant e WHERE e.email = :v", Etudiant.class)
                .setParameter("v", email).getResultStream().findFirst().orElse(null));
    }

    public Etudiant findByMatricule(String matricule) {
        return JpaUtil.lire(em -> em.createQuery("SELECT e FROM Etudiant e WHERE e.matricule = :v", Etudiant.class)
                .setParameter("v", matricule).getResultStream().findFirst().orElse(null));
    }

    public Etudiant update(Etudiant e) {
        return JpaUtil.transaction(em -> em.merge(e));
    }

    /** Les notes de l'étudiant sont supprimées avant lui (même transaction). */
    public boolean delete(Long id) {
        return JpaUtil.transaction(em -> {
            Etudiant e = em.find(Etudiant.class, id);
            if (e == null) return false;
            em.createQuery("DELETE FROM Note n WHERE n.etudiant.id = :id").setParameter("id", id).executeUpdate();
            em.remove(e);
            return true;
        });
    }
}
