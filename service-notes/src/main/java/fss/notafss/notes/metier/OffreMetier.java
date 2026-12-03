package fss.notafss.notes.metier;

import fss.notafss.notes.dao.CertificatDAO;
import fss.notafss.notes.dao.CompetenceDAO;
import fss.notafss.notes.dao.OffreDAO;
import fss.notafss.notes.dto.BonusDTO;
import fss.notafss.notes.dto.CritereDTO;
import fss.notafss.notes.dto.OffreDTO;
import fss.notafss.notes.dto.OffreRequest;
import fss.notafss.notes.exception.ApiException;
import fss.notafss.notes.model.Certificat;
import fss.notafss.notes.model.Competence;
import fss.notafss.notes.model.Critere;
import fss.notafss.notes.model.Offre;
import fss.notafss.notes.model.OffreCertificat;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Règles métier des offres : référence unique, critères pondérés dont la somme vaut 100, bonus 0..10. */
public class OffreMetier {

    private static final Pattern REFERENCE = Pattern.compile("^OFF-[0-9]{4}-[0-9]{3}$");

    private final OffreDAO offres;
    private final CompetenceDAO competences;
    private final CertificatDAO certificats;

    public OffreMetier() {
        this(new OffreDAO(), new CompetenceDAO(), new CertificatDAO());
    }

    public OffreMetier(OffreDAO offres, CompetenceDAO competences, CertificatDAO certificats) {
        this.offres = offres;
        this.competences = competences;
        this.certificats = certificats;
    }

    public List<OffreDTO> lister() {
        return offres.findAll().stream().map(OffreDTO::de).toList();
    }

    public OffreDTO trouver(Long id) {
        return OffreDTO.de(chercher(id));
    }

    private Offre chercher(Long id) {
        Offre o = offres.findById(id);
        if (o == null) throw new ApiException(404, "Offre " + id + " introuvable.");
        return o;
    }

    public OffreDTO creer(OffreRequest r) {
        Offre o = construire(r);
        if (offres.findByReference(o.getReference()) != null) {
            throw new ApiException(409, "La référence " + o.getReference() + " existe déjà.");
        }
        offres.save(o);
        return OffreDTO.de(o);
    }

    public OffreDTO modifier(Long id, OffreRequest r) {
        chercher(id);
        Offre o = construire(r);
        Offre autre = offres.findByReference(o.getReference());
        if (autre != null && !autre.getId().equals(id)) {
            throw new ApiException(409, "La référence " + o.getReference() + " existe déjà.");
        }
        o.setId(id);
        return OffreDTO.de(offres.update(o));
    }

    public void supprimer(Long id) {
        if (!offres.delete(id)) throw new ApiException(404, "Offre " + id + " introuvable.");
    }

    /** Valide la requête et construit l'entité (400 pour une donnée invalide, 422 si les poids ne font pas 100). */
    private Offre construire(OffreRequest r) {
        if (r == null) throw new ApiException(400, "Corps JSON manquant.");
        String reference = Validation.obligatoire("référence", r.getReference()).toUpperCase();
        if (!REFERENCE.matcher(reference).matches()) {
            throw new ApiException(400, "Référence invalide (format attendu : OFF-AAAA-NNN, ex. OFF-2027-014).");
        }
        Offre o = new Offre();
        o.setReference(reference);
        o.setTitre(Validation.obligatoire("titre", r.getTitre()));
        o.setEntreprise(Validation.obligatoire("entreprise", r.getEntreprise()));
        String type = r.getType() == null ? "" : r.getType().trim().toUpperCase();
        if (!type.equals("STAGE") && !type.equals("EMPLOI")) {
            throw new ApiException(400, "Type d'offre invalide : STAGE ou EMPLOI.");
        }
        o.setType(type);
        if (r.getPlaces() == null || r.getPlaces() < 1) {
            throw new ApiException(400, "Le nombre de places doit être au moins 1.");
        }
        o.setPlaces(r.getPlaces());
        String langue = r.getLangue() == null || r.getLangue().isBlank() ? null : r.getLangue().trim();
        String niveau = r.getNiveauMin() == null || r.getNiveauMin().isBlank() ? null : Validation.niveauCecrl(r.getNiveauMin());
        if (niveau != null && langue == null) {
            throw new ApiException(400, "Un niveau minimal exige une langue.");
        }
        o.setLangue(langue);
        o.setNiveauMin(niveau);

        if (r.getCriteres() == null || r.getCriteres().isEmpty()) {
            throw new ApiException(400, "L'offre doit avoir au moins un critère.");
        }
        int somme = 0;
        Set<String> vus = new HashSet<>();
        for (CritereDTO c : r.getCriteres()) {
            String code = Validation.obligatoire("compétence", c.getCompetence()).toUpperCase();
            if (!vus.add(code)) throw new ApiException(400, "Compétence en double dans les critères : " + code + ".");
            if (c.getPoids() < 1 || c.getPoids() > 100) {
                throw new ApiException(400, "Le poids de " + code + " doit être compris entre 1 et 100.");
            }
            Competence comp = competences.findByCode(code);
            if (comp == null) throw new ApiException(400, "Compétence inconnue : " + code + ".");
            Critere cr = new Critere();
            cr.setOffre(o);
            cr.setCompetence(comp);
            cr.setPoids(c.getPoids());
            o.getCriteres().add(cr);
            somme += c.getPoids();
        }
        if (somme != 100) {
            throw new ApiException(422, "La somme des poids doit valoir 100 % (actuellement " + somme + " %).");
        }
        if (type.equals("STAGE") && o.getCriteres().stream().allMatch(c -> c.getCompetence().isTransversale())) {
            throw new ApiException(422, "Stage : aucun critère non transversal à évaluer (les compétences transversales sont ignorées).");
        }
        Set<Long> certs = new HashSet<>();
        if (r.getBonus() != null) {
            for (BonusDTO b : r.getBonus()) {
                if (b.getCertificatId() == null) throw new ApiException(400, "Bonus sans certificat.");
                if (!certs.add(b.getCertificatId())) throw new ApiException(400, "Certificat en double dans les bonus.");
                if (b.getBonus() < 0 || b.getBonus() > 10) {
                    throw new ApiException(400, "Le bonus d'un certificat doit être compris entre 0 et 10 points.");
                }
                Certificat cert = certificats.findById(b.getCertificatId());
                if (cert == null) throw new ApiException(400, "Certificat inconnu : " + b.getCertificatId() + ".");
                OffreCertificat oc = new OffreCertificat();
                oc.setOffre(o);
                oc.setCertificat(cert);
                oc.setBonus(b.getBonus());
                o.getBonus().add(oc);
            }
        }
        return o;
    }
}
