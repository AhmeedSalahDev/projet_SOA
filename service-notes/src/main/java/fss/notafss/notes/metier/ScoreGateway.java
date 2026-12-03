package fss.notafss.notes.metier;

import fss.notafss.notes.dto.DemandeScoreDTO;
import fss.notafss.notes.dto.ScoreDTO;

/** Accès à l'opération SOAP calculerScore du service Calcul (seule source officielle du score). */
@FunctionalInterface
public interface ScoreGateway {

    ScoreDTO calculerScore(DemandeScoreDTO demande);
}
