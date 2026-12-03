public ResultatScore calculerScore(DemandeScore d) throws CriteresInvalidesException {
    valider(d);                                     // 1. poids 1..100, somme = 100 → sinon SOAP Fault
    boolean stage = d.getTypeOffre().equals("STAGE");
    int retenu = 0;                                 // 3. stage : compétences transversales retirées
    for (CritereScore c : d.getCriteres())
        if (!(stage && c.isTransversale())) retenu += c.getPoids();

    double base = 0;                                // 4. base = Σ poids effectif × %
    for (CritereScore c : d.getCriteres()) {
        boolean retire = stage && c.isTransversale();
        double poidsEffectif = retire ? 0 : c.getPoids() * 100.0 / retenu;
        base += poidsEffectif * pourcentage(c) / 100;   // non évaluée → 0 + « incomplet »
    }
    if (rangNiveau(d.getNiveauEtudiant()) < rangNiveau(d.getNiveauRequis()))
        return elimine("Langue < " + d.getNiveauRequis());   // 2. seuil éliminatoire
    return score(base, base + bonus(d));            // 5. + certificats, plafond 100
}
