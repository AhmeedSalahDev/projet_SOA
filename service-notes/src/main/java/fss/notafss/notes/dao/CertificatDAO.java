package fss.notafss.notes.dao;

import fss.notafss.notes.model.Certificat;

import java.util.List;

/** DAO du référentiel des certificats. */
public class CertificatDAO {

    public List<Certificat> findAll() {
        return JpaUtil.lire(em -> em.createQuery("SELECT c FROM Certificat c ORDER BY c.code", Certificat.class)
                .getResultList());
    }

    public Certificat findById(Long id) {
        return JpaUtil.lire(em -> em.find(Certificat.class, id));
    }
}
