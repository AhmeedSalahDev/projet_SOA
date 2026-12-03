package fss.notafss.notes.metier;

import fss.notafss.notes.dao.EtudiantDAO;
import fss.notafss.notes.dao.NoteDAO;
import fss.notafss.notes.dto.ResultatDTO;
import fss.notafss.notes.exception.ApiException;
import fss.notafss.notes.model.Etudiant;
import fss.notafss.notes.model.Note;

import java.util.List;

/** Résultat d'un étudiant : rassemble ses notes puis délègue le calcul officiel au service SOAP. */
public class ResultatMetier {

    private final EtudiantDAO etudiants;
    private final NoteDAO notes;
    private final CalculGateway calcul;

    public ResultatMetier() {
        this(new EtudiantDAO(), new NoteDAO(), new SoapCalculGateway());
    }

    public ResultatMetier(EtudiantDAO etudiants, NoteDAO notes, CalculGateway calcul) {
        this.etudiants = etudiants;
        this.notes = notes;
        this.calcul = calcul;
    }

    public ResultatDTO resultat(Long etudiantId) {
        Etudiant e = etudiants.findById(etudiantId);
        if (e == null) throw new ApiException(404, "Étudiant " + etudiantId + " introuvable.");
        List<Note> liste = notes.findByEtudiant(etudiantId);
        if (liste.isEmpty()) {
            throw new ApiException(404, "Aucune note pour l'étudiant " + etudiantId + " : résultat impossible à calculer.");
        }
        try {
            return calcul.calculer(e, liste);
        } catch (ApiException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new ApiException(503, "Service Calcul indisponible : " + ex.getMessage());
        }
    }
}
