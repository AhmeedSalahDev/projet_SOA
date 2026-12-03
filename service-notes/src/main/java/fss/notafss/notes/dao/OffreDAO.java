package fss.notafss.notes.dao;

import fss.notafss.notes.model.Certificat;
import fss.notafss.notes.model.Competence;
import fss.notafss.notes.model.Critere;
import fss.notafss.notes.model.Offre;
import fss.notafss.notes.model.OffreCertificat;
import jakarta.persistence.EntityManager;

import java.util.List;

/** DAO des offres (critères et bonus chargés avec l'offre, enregistrés en cascade). */
public class OffreDAO {

    /** Charge les collections pendant que l'EntityManager est ouvert. */
    private static Offre charger(Offre o) {
        if (o != null) {
            o.getCriteres().size();
            o.getBonus().size();
        }
        return o;
    }

    public List<Offre> findAll() {
        return JpaUtil.lire(em -> {
            List<Offre> l = em.createQuery("SELECT o FROM Offre o ORDER BY o.reference", Offre.class).getResultList();
            l.forEach(OffreDAO::charger);
            return l;
        });
    }

    public Offre findById(Long id) {
        return JpaUtil.lire(em -> charger(em.find(Offre.class, id)));
    }

    public Offre findByReference(String reference) {
        return JpaUtil.lire(em -> em.createQuery("SELECT o FROM Offre o WHERE o.reference = :r", Offre.class)
                .setParameter("r", reference).getResultStream().findFirst().orElse(null));
    }

    /**
     * Remplace les compétences et certificats détachés par les entités gérées (em.find, pas une simple référence :
     * un proxy non initialisé ferait échouer OffreDTO.de() après la fermeture de l'EntityManager).
     */
    private static void rattacher(EntityManager em, Offre cible, List<Critere> criteres, List<OffreCertificat> bonus) {
        for (Critere c : criteres) {
            c.setOffre(cible);
            c.setCompetence(em.find(Competence.class, c.getCompetence().getId()));
            cible.getCriteres().add(c);
        }
        for (OffreCertificat b : bonus) {
            b.setOffre(cible);
            b.setCertificat(em.find(Certificat.class, b.getCertificat().getId()));
            cible.getBonus().add(b);
        }
    }

    public void save(Offre o) {
        JpaUtil.transaction(em -> {
            List<Critere> criteres = List.copyOf(o.getCriteres());
            List<OffreCertificat> bonus = List.copyOf(o.getBonus());
            o.getCriteres().clear();
            o.getBonus().clear();
            rattacher(em, o, criteres, bonus);
            em.persist(o);
            return null;
        });
    }

    /**
     * Met à jour l'offre et remplace ses critères : les anciens sont supprimés (flush) AVANT
     * l'insertion des nouveaux, sinon la contrainte UNIQUE(offre_id, competence_id) serait violée.
     */
    public Offre update(Offre o) {
        return JpaUtil.transaction(em -> {
            Offre g = em.find(Offre.class, o.getId());
            g.setReference(o.getReference());
            g.setTitre(o.getTitre());
            g.setEntreprise(o.getEntreprise());
            g.setType(o.getType());
            g.setPlaces(o.getPlaces());
            g.setLangue(o.getLangue());
            g.setNiveauMin(o.getNiveauMin());
            g.getCriteres().clear();
            g.getBonus().clear();
            em.flush();
            rattacher(em, g, o.getCriteres(), o.getBonus());
            return charger(g);
        });
    }

    public boolean delete(Long id) {
        return JpaUtil.transaction(em -> {
            Offre o = em.find(Offre.class, id);
            if (o == null) return false;
            em.remove(o);
            return true;
        });
    }
}
