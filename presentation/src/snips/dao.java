public class EtudiantDAO {
    public void save(Etudiant e) {                         // CREATE → INSERT
        JpaUtil.transaction(em -> { em.persist(e); return null; });
    }
    public Etudiant findById(Long id) {                    // READ → SELECT
        return JpaUtil.lire(em -> em.find(Etudiant.class, id));
    }
    public Etudiant update(Etudiant e) {                   // UPDATE
        return JpaUtil.transaction(em -> em.merge(e));
    }
    public boolean delete(Long id) { ... em.remove(e); ... }   // DELETE
}
