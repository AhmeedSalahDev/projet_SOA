package fss.notafss.notes.metier;

import fss.notafss.notes.dto.ResultatDTO;
import fss.notafss.notes.model.Etudiant;
import fss.notafss.notes.model.Note;

import java.util.List;

/** Accès au service Calcul (SOAP). L'implémentation réelle utilise le proxy généré par wsimport. */
@FunctionalInterface
public interface CalculGateway {

    ResultatDTO calculer(Etudiant etudiant, List<Note> notes);
}
