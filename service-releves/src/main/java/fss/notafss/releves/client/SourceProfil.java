package fss.notafss.releves.client;

import fss.notafss.releves.dto.ProfilNotes;

/** D'où vient le profil d'employabilité du CV (en production : le service Notes, via REST). */
@FunctionalInterface
public interface SourceProfil {

    ProfilNotes profil(Long etudiantId);
}
