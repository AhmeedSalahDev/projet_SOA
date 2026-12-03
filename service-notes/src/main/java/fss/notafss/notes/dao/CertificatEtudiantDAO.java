package fss.notafss.notes.dao;

import fss.notafss.notes.model.CertificatEtudiant;

import java.util.List;

/** DAO des certificats obtenus par les étudiants. */
public class CertificatEtudiantDAO {

    public List<CertificatEtudiant> findByEtudiant(Long etudiantId) {
        return JpaUtil.lire(em -> em.createQuery(
                        "SELECT c FROM CertificatEtudiant c JOIN FETCH c.certificat WHERE c.etudiant.id = :id "
                                + "ORDER BY c.certificat.code", CertificatEtudiant.class)
                .setParameter("id", etudiantId).getResultList());
    }

    public void save(CertificatEtudiant c) {
        JpaUtil.transaction(em -> { em.persist(c); return null; });
    }

    public boolean delete(Long etudiantId, Long certificatId) {
        return JpaUtil.transaction(em -> em.createQuery(
                        "DELETE FROM CertificatEtudiant c WHERE c.etudiant.id = :e AND c.certificat.id = :c")
                .setParameter("e", etudiantId).setParameter("c", certificatId).executeUpdate() > 0);
    }
}
