package fss.notafss.notes.metier;

import fss.notafss.notes.model.CertificatEtudiant;
import fss.notafss.notes.model.Competence;
import fss.notafss.notes.model.Etudiant;
import fss.notafss.notes.model.LangueEtudiant;
import fss.notafss.notes.model.Note;
import fss.notafss.notes.model.Offre;

import java.util.List;

/** Données nécessaires au classement (implémentée par JPA, remplaçable par un faux dans les tests). */
public interface SourceCandidats {

    Offre offre(Long id);

    List<Offre> offres();

    List<Etudiant> etudiants();

    Etudiant etudiant(Long id);

    List<Note> notes(Long etudiantId);

    List<Competence> competences();

    List<LangueEtudiant> langues(Long etudiantId);

    List<CertificatEtudiant> certificats(Long etudiantId);
}
