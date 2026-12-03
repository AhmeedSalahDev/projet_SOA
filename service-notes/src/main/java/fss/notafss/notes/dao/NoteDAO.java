package fss.notafss.notes.dao;

import fss.notafss.notes.model.Note;

import java.util.List;

/** DAO des notes (les relations étudiant / matière sont chargées avec la note). */
public class NoteDAO {

    public void save(Note n) {
        JpaUtil.transaction(em -> { em.persist(n); return null; });
    }

    public Note findById(Long id) {
        return JpaUtil.lire(em -> em.find(Note.class, id));
    }

    public List<Note> findAll() {
        return JpaUtil.lire(em -> em.createQuery(
                "SELECT n FROM Note n JOIN FETCH n.etudiant JOIN FETCH n.matiere ORDER BY n.etudiant.nom, n.matiere.code",
                Note.class).getResultList());
    }

    public List<Note> findByEtudiant(Long etudiantId) {
        return JpaUtil.lire(em -> em.createQuery(
                        "SELECT n FROM Note n JOIN FETCH n.etudiant JOIN FETCH n.matiere "
                                + "WHERE n.etudiant.id = :id ORDER BY n.matiere.code", Note.class)
                .setParameter("id", etudiantId).getResultList());
    }

    /** Vrai si l'étudiant a déjà une note dans cette matière (contrainte d'unicité). */
    public boolean existe(Long etudiantId, Long matiereId) {
        return JpaUtil.lire(em -> em.createQuery(
                        "SELECT COUNT(n) FROM Note n WHERE n.etudiant.id = :e AND n.matiere.id = :m", Long.class)
                .setParameter("e", etudiantId).setParameter("m", matiereId).getSingleResult() > 0);
    }

    public Note update(Note n) {
        return JpaUtil.transaction(em -> em.merge(n));
    }

    public boolean delete(Long id) {
        return JpaUtil.transaction(em -> {
            Note n = em.find(Note.class, id);
            if (n == null) return false;
            em.remove(n);
            return true;
        });
    }
}
