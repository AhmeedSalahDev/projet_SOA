package fss.notafss.notes.dto;

import fss.notafss.notes.model.Critere;
import fss.notafss.notes.model.Offre;
import fss.notafss.notes.model.OffreCertificat;

/** Offre renvoyée en JSON (mêmes champs que la requête, plus l'identifiant). */
public class OffreDTO extends OffreRequest {

    private Long id;

    public static OffreDTO de(Offre o) {
        OffreDTO d = new OffreDTO();
        d.id = o.getId();
        d.setReference(o.getReference());
        d.setTitre(o.getTitre());
        d.setEntreprise(o.getEntreprise());
        d.setType(o.getType());
        d.setPlaces(o.getPlaces());
        d.setLangue(o.getLangue());
        d.setNiveauMin(o.getNiveauMin());
        for (Critere c : o.getCriteres()) {
            CritereDTO cd = new CritereDTO(c.getCompetence().getCode(), c.getPoids());
            cd.setTransversale(c.getCompetence().isTransversale());
            d.getCriteres().add(cd);
        }
        for (OffreCertificat b : o.getBonus()) {
            BonusDTO bd = new BonusDTO(b.getCertificat().getId(), b.getBonus());
            bd.setCode(b.getCertificat().getCode());
            d.getBonus().add(bd);
        }
        return d;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
}
