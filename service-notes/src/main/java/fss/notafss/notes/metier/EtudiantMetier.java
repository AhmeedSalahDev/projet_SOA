package fss.notafss.notes.metier;

import fss.notafss.notes.dao.EtudiantDAO;
import fss.notafss.notes.exception.ApiException;
import fss.notafss.notes.model.Etudiant;

import java.util.List;

/** Règles métier des étudiants : validation, unicité (matricule, email), ressource absente. */
public class EtudiantMetier {

    private final EtudiantDAO dao;

    public EtudiantMetier() {
        this(new EtudiantDAO());
    }

    public EtudiantMetier(EtudiantDAO dao) {
        this.dao = dao;
    }

    public List<Etudiant> lister(String q) {
        return (q == null || q.isBlank()) ? dao.findAll() : dao.rechercher(q.trim());
    }

    public Etudiant trouver(Long id) {
        Etudiant e = dao.findById(id);
        if (e == null) throw new ApiException(404, "Étudiant " + id + " introuvable.");
        return e;
    }

    public Etudiant creer(Etudiant e) {
        valider(e);
        if (dao.findByMatricule(e.getMatricule()) != null) {
            throw new ApiException(409, "Le matricule " + e.getMatricule() + " existe déjà.");
        }
        if (dao.findByEmail(e.getEmail()) != null) {
            throw new ApiException(409, "L'email " + e.getEmail() + " est déjà utilisé.");
        }
        e.setId(null);
        dao.save(e);
        return e;
    }

    public Etudiant modifier(Long id, Etudiant donnees) {
        trouver(id);
        valider(donnees);
        Etudiant autre = dao.findByMatricule(donnees.getMatricule());
        if (autre != null && !autre.getId().equals(id)) {
            throw new ApiException(409, "Le matricule " + donnees.getMatricule() + " existe déjà.");
        }
        autre = dao.findByEmail(donnees.getEmail());
        if (autre != null && !autre.getId().equals(id)) {
            throw new ApiException(409, "L'email " + donnees.getEmail() + " est déjà utilisé.");
        }
        donnees.setId(id);
        return dao.update(donnees);
    }

    public void supprimer(Long id) {
        if (!dao.delete(id)) throw new ApiException(404, "Étudiant " + id + " introuvable.");
    }

    private void valider(Etudiant e) {
        if (e == null) throw new ApiException(400, "Corps JSON manquant.");
        e.setMatricule(Validation.obligatoire("matricule", e.getMatricule()));
        e.setNom(Validation.obligatoire("nom", e.getNom()));
        e.setPrenom(Validation.obligatoire("prenom", e.getPrenom()));
        e.setEmail(Validation.obligatoire("email", e.getEmail()).toLowerCase());
        Validation.matricule(e.getMatricule());
        Validation.email(e.getEmail());
    }
}
