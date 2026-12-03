for (Etudiant e : source.etudiants()) {                 // un appel SOAP par étudiant
    ScoreDTO s = score.calculerScore(demande(offre, competences, source.notes(e.getId()),
                 source.langues(e.getId()), source.certificats(e.getId())));
    lignes.add(ligne(e, s));
}
lignes.sort(comparing(LigneClassementDTO::isElimine)       // éliminés à la fin
        .thenComparing(LigneClassementDTO::getScore, reverseOrder())
        .thenComparing(l -> moyenne(l), reverseOrder())   // départage : moyenne (SOAP)
        .thenComparing(LigneClassementDTO::getMatricule));
int places = offre.getPlaces();
for (LigneClassementDTO l : lignes) {
    if (l.isElimine())                                 l.setDecision("ELIMINE");
    else if (l.getScore() >= SEUIL && places-- > 0)    l.setDecision("RETENU");
    else if (l.getScore() >= SEUIL)                    l.setDecision("LISTE_ATTENTE");
    else                                               l.setDecision("NON_RETENU");
}
