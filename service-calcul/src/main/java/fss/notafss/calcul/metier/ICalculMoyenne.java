package fss.notafss.calcul.metier;

import fss.notafss.calcul.exception.NotesInvalidesException;
import fss.notafss.calcul.model.LigneNote;
import fss.notafss.calcul.model.ResultatMoyenne;

import java.util.List;

/** Contrat de la couche métier (indépendant de SOAP). */
public interface ICalculMoyenne {

    ResultatMoyenne calculerMoyenne(List<LigneNote> lignes) throws NotesInvalidesException;

    String determinerMention(double moyenne);
}
