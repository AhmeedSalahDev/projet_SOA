package fss.notafss.notes.metier;

import fss.notafss.notes.dao.EtudiantDAO;
import fss.notafss.notes.dao.MatiereDAO;
import fss.notafss.notes.dao.NoteDAO;
import fss.notafss.notes.dto.NoteDTO;
import fss.notafss.notes.dto.NoteRequest;
import fss.notafss.notes.exception.ApiException;
import fss.notafss.notes.model.Etudiant;
import fss.notafss.notes.model.Matiere;
import fss.notafss.notes.model.Note;

import java.util.List;

/** Règles métier des notes : bornes 0..20, étudiant et matière existants, une note par couple. */
public class NoteMetier {

    private final NoteDAO notes;
    private final EtudiantDAO etudiants;
    private final MatiereDAO matieres;

    public NoteMetier() {
        this(new NoteDAO(), new EtudiantDAO(), new MatiereDAO());
    }

    public NoteMetier(NoteDAO notes, EtudiantDAO etudiants, MatiereDAO matieres) {
        this.notes = notes;
        this.etudiants = etudiants;
        this.matieres = matieres;
    }

    public List<NoteDTO> lister(Long etudiantId) {
        List<Note> liste = etudiantId == null ? notes.findAll() : notes.findByEtudiant(etudiantId);
        return liste.stream().map(NoteDTO::de).toList();
    }

    public List<NoteDTO> notesEtudiant(Long etudiantId) {
        if (etudiants.findById(etudiantId) == null) {
            throw new ApiException(404, "Étudiant " + etudiantId + " introuvable.");
        }
        return lister(etudiantId);
    }

    public NoteDTO trouver(Long id) {
        return NoteDTO.de(chercher(id));
    }

    public NoteDTO creer(NoteRequest req) {
        if (req == null) throw new ApiException(400, "Corps JSON manquant.");
        if (req.getEtudiantId() == null || req.getMatiereId() == null) {
            throw new ApiException(400, "Les champs « etudiantId » et « matiereId » sont obligatoires.");
        }
        Validation.note(req.getValeur());
        Etudiant e = etudiants.findById(req.getEtudiantId());
        if (e == null) throw new ApiException(404, "Étudiant " + req.getEtudiantId() + " introuvable.");
        Matiere m = matieres.findById(req.getMatiereId());
        if (m == null) throw new ApiException(404, "Matière " + req.getMatiereId() + " introuvable.");
        if (notes.existe(e.getId(), m.getId())) {
            throw new ApiException(409, "Cet étudiant a déjà une note en " + m.getCode()
                    + " : modifiez-la (PUT) au lieu d'en créer une nouvelle.");
        }
        Note n = new Note();
        n.setEtudiant(e);
        n.setMatiere(m);
        n.setValeur(req.getValeur());
        notes.save(n);
        return NoteDTO.de(n);
    }

    /** Seule la valeur d'une note est modifiable (l'étudiant et la matière restent les mêmes). */
    public NoteDTO modifier(Long id, NoteRequest req) {
        if (req == null) throw new ApiException(400, "Corps JSON manquant.");
        Validation.note(req.getValeur());
        Note n = chercher(id);
        n.setValeur(req.getValeur());
        return NoteDTO.de(notes.update(n));
    }

    public void supprimer(Long id) {
        if (!notes.delete(id)) throw new ApiException(404, "Note " + id + " introuvable.");
    }

    private Note chercher(Long id) {
        Note n = notes.findById(id);
        if (n == null) throw new ApiException(404, "Note " + id + " introuvable.");
        return n;
    }
}
