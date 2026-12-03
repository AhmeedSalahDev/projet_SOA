package fss.notafss.notes.dao;

import fss.notafss.notes.model.Competence;

import java.util.List;

/** DAO des compétences (avec les matières qui les alimentent). */
public class CompetenceDAO {

    public List<Competence> findAll() {
        return JpaUtil.lire(em -> em.createQuery(
                "SELECT DISTINCT c FROM Competence c LEFT JOIN FETCH c.matieres ORDER BY c.id", Competence.class)
                .getResultList());
    }

    public Competence findByCode(String code) {
        return JpaUtil.lire(em -> em.createQuery("SELECT c FROM Competence c WHERE c.code = :c", Competence.class)
                .setParameter("c", code).getResultStream().findFirst().orElse(null));
    }
}
