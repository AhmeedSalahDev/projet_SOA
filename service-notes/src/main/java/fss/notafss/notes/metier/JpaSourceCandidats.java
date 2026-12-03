package fss.notafss.notes.metier;

import fss.notafss.notes.dao.CertificatEtudiantDAO;
import fss.notafss.notes.dao.CompetenceDAO;
import fss.notafss.notes.dao.EtudiantDAO;
import fss.notafss.notes.dao.LangueDAO;
import fss.notafss.notes.dao.NoteDAO;
import fss.notafss.notes.dao.OffreDAO;
import fss.notafss.notes.model.CertificatEtudiant;
import fss.notafss.notes.model.Competence;
import fss.notafss.notes.model.Etudiant;
import fss.notafss.notes.model.LangueEtudiant;
import fss.notafss.notes.model.Note;
import fss.notafss.notes.model.Offre;

import java.util.List;

/** Source des candidats lue dans MySQL à travers les DAO. */
public class JpaSourceCandidats implements SourceCandidats {

    private final OffreDAO offres = new OffreDAO();
    private final EtudiantDAO etudiants = new EtudiantDAO();
    private final NoteDAO notes = new NoteDAO();
    private final CompetenceDAO competences = new CompetenceDAO();
    private final LangueDAO langues = new LangueDAO();
    private final CertificatEtudiantDAO certificats = new CertificatEtudiantDAO();

    @Override public Offre offre(Long id) { return offres.findById(id); }
    @Override public List<Offre> offres() { return offres.findAll(); }
    @Override public List<Etudiant> etudiants() { return etudiants.findAll(); }
    @Override public Etudiant etudiant(Long id) { return etudiants.findById(id); }
    @Override public List<Note> notes(Long etudiantId) { return notes.findByEtudiant(etudiantId); }
    @Override public List<Competence> competences() { return competences.findAll(); }
    @Override public List<LangueEtudiant> langues(Long etudiantId) { return langues.findByEtudiant(etudiantId); }
    @Override public List<CertificatEtudiant> certificats(Long etudiantId) { return certificats.findByEtudiant(etudiantId); }
}
