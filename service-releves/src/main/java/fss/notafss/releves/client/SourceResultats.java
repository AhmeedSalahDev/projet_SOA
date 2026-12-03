package fss.notafss.releves.client;

import fss.notafss.releves.dto.ResultatNotes;

/** D'où viennent les données du relevé (en production : le service Notes, via REST). */
@FunctionalInterface
public interface SourceResultats {

    ResultatNotes resultat(Long etudiantId);
}
