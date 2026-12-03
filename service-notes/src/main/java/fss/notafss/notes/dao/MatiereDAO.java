package fss.notafss.notes.dao;

import fss.notafss.notes.model.Matiere;

import java.util.List;

/** DAO des matières. */
public class MatiereDAO {

    public void save(Matiere m) {
        JpaUtil.transaction(em -> { em.persist(m); return null; });
    }

    public Matiere findById(Long id) {
        return JpaUtil.lire(em -> em.find(Matiere.class, id));
    }

    public List<Matiere> findAll() {
        return JpaUtil.lire(em -> em.createQuery("SELECT m FROM Matiere m ORDER BY m.code", Matiere.class)
                .getResultList());
    }

    public Matiere findByCode(String code) {
        return JpaUtil.lire(em -> em.createQuery("SELECT m FROM Matiere m WHERE m.code = :c", Matiere.class)
                .setParameter("c", code).getResultStream().findFirst().orElse(null));
    }

    public Matiere update(Matiere m) {
        return JpaUtil.transaction(em -> em.merge(m));
    }

    public boolean delete(Long id) {
        return JpaUtil.transaction(em -> {
            Matiere m = em.find(Matiere.class, id);
            if (m == null) return false;
            em.createQuery("DELETE FROM Note n WHERE n.matiere.id = :id").setParameter("id", id).executeUpdate();
            em.remove(m);
            return true;
        });
    }
}
