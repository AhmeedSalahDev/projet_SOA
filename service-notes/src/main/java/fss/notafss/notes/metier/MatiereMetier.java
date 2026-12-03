package fss.notafss.notes.metier;

import fss.notafss.notes.dao.MatiereDAO;
import fss.notafss.notes.exception.ApiException;
import fss.notafss.notes.model.Matiere;

import java.util.List;

/** Règles métier des matières : code unique au format SOA301, coefficient 1 à 5. */
public class MatiereMetier {

    private final MatiereDAO dao;

    public MatiereMetier() {
        this(new MatiereDAO());
    }

    public MatiereMetier(MatiereDAO dao) {
        this.dao = dao;
    }

    public List<Matiere> lister() {
        return dao.findAll();
    }

    public Matiere trouver(Long id) {
        Matiere m = dao.findById(id);
        if (m == null) throw new ApiException(404, "Matière " + id + " introuvable.");
        return m;
    }

    public Matiere creer(Matiere m) {
        valider(m);
        if (dao.findByCode(m.getCode()) != null) {
            throw new ApiException(409, "Le code matière " + m.getCode() + " existe déjà.");
        }
        m.setId(null);
        dao.save(m);
        return m;
    }

    public Matiere modifier(Long id, Matiere donnees) {
        Matiere existante = trouver(id);
        valider(donnees);
        Matiere autre = dao.findByCode(donnees.getCode());
        if (autre != null && !autre.getId().equals(id)) {
            throw new ApiException(409, "Le code matière " + donnees.getCode() + " existe déjà.");
        }
        donnees.setId(id);
        // Le JSON reçu ne contient pas la compétence : on garde celle de la matière (sinon merge l'efface)
        donnees.setCompetence(existante.getCompetence());
        return dao.update(donnees);
    }

    public void supprimer(Long id) {
        if (!dao.delete(id)) throw new ApiException(404, "Matière " + id + " introuvable.");
    }

    private void valider(Matiere m) {
        if (m == null) throw new ApiException(400, "Corps JSON manquant.");
        m.setCode(Validation.obligatoire("code", m.getCode()).toUpperCase());
        m.setNom(Validation.obligatoire("nom", m.getNom()));
        Validation.codeMatiere(m.getCode());
        Validation.coefficient(m.getCoefficient());
    }
}
