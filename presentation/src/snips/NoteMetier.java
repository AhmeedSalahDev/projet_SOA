public NoteDTO creer(NoteRequest req) {
    Validation.note(req.getValeur());                 // 0..20 sinon 400
    Etudiant e = etudiants.findById(req.getEtudiantId());
    if (e == null) throw new ApiException(404, "Étudiant introuvable.");
    Matiere m = matieres.findById(req.getMatiereId());
    if (m == null) throw new ApiException(404, "Matière introuvable.");
    if (notes.existe(e.getId(), m.getId()))           // une note par couple
        throw new ApiException(409, "Déjà une note en " + m.getCode());
    Note n = new Note();
    n.setEtudiant(e); n.setMatiere(m); n.setValeur(req.getValeur());
    notes.save(n);                                    // DAO → persist → INSERT
    return NoteDTO.de(n);
}
