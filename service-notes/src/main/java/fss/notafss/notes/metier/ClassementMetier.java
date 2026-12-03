package fss.notafss.notes.metier;

import fss.notafss.notes.dto.ClassementDTO;
import fss.notafss.notes.dto.CompetenceDTO;
import fss.notafss.notes.dto.CritereScoreDTO;
import fss.notafss.notes.dto.DemandeScoreDTO;
import fss.notafss.notes.dto.LigneClassementDTO;
import fss.notafss.notes.dto.OffreScoreDTO;
import fss.notafss.notes.dto.ScoreDTO;
import fss.notafss.notes.exception.ApiException;
import fss.notafss.notes.model.CertificatEtudiant;
import fss.notafss.notes.model.Competence;
import fss.notafss.notes.model.Critere;
import fss.notafss.notes.model.Etudiant;
import fss.notafss.notes.model.LangueEtudiant;
import fss.notafss.notes.model.Note;
import fss.notafss.notes.model.Offre;
import fss.notafss.notes.model.OffreCertificat;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Classement des étudiants pour une offre. Le score de chaque étudiant est demandé au service
 * Calcul (SOAP calculerScore) ; ce service-ci ne fait que trier et appliquer les places.
 */
public class ClassementMetier {

    /** Score minimal pour être retenu ou mis en liste d'attente. */
    public static final double SEUIL_DECISION = 50.0;

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final SourceCandidats source;
    private final ScoreGateway score;
    private final CalculGateway calcul;

    public ClassementMetier() {
        this(new JpaSourceCandidats(), new SoapCalculGateway(), new SoapCalculGateway());
    }

    public ClassementMetier(SourceCandidats source, ScoreGateway score, CalculGateway calcul) {
        this.source = source;
        this.score = score;
        this.calcul = calcul;
    }

    public ClassementDTO classement(Long offreId) {
        Offre offre = source.offre(offreId);
        if (offre == null) throw new ApiException(404, "Offre " + offreId + " introuvable.");
        List<Competence> competences = source.competences();

        List<LigneClassementDTO> lignes = new ArrayList<>();
        for (Etudiant e : source.etudiants()) {
            ScoreDTO s = score.calculerScore(demande(offre, competences, source.notes(e.getId()),
                    source.langues(e.getId()), source.certificats(e.getId())));
            LigneClassementDTO l = new LigneClassementDTO();
            l.setEtudiantId(e.getId());
            l.setMatricule(e.getMatricule());
            l.setNom(e.getNom());
            l.setPrenom(e.getPrenom());
            l.setScore(s.getScore());
            l.setBase(s.getBase());
            l.setBonus(s.getBonus());
            l.setIncomplet(s.isIncomplet());
            l.setElimine(s.isElimine());
            l.setMotif(s.getMotif());
            l.setDetails(s.getDetails());
            lignes.add(l);
        }

        // Tri : non éliminés d'abord, score décroissant, puis moyenne générale (SOAP), puis matricule
        Map<Long, Double> moyennes = new HashMap<>();
        Comparator<LigneClassementDTO> ordre = Comparator
                .comparing(LigneClassementDTO::isElimine)
                .thenComparing(LigneClassementDTO::getScore, Comparator.reverseOrder())
                .thenComparing(l -> moyennes.computeIfAbsent(l.getEtudiantId(), this::moyenne), Comparator.reverseOrder())
                .thenComparing(LigneClassementDTO::getMatricule);
        lignes.sort(ordre);

        int places = offre.getPlaces();
        int rang = 0;
        for (LigneClassementDTO l : lignes) {
            l.setRang(++rang);
            if (l.isElimine()) {
                l.setDecision("ELIMINE");
            } else if (l.getScore() >= SEUIL_DECISION && places > 0) {
                l.setDecision("RETENU");
                places--;
            } else if (l.getScore() >= SEUIL_DECISION) {
                l.setDecision("LISTE_ATTENTE");
            } else {
                l.setDecision("NON_RETENU");
            }
        }

        ClassementDTO c = new ClassementDTO();
        c.setOffreId(offre.getId());
        c.setReference(offre.getReference());
        c.setTitre(offre.getTitre());
        c.setEntreprise(offre.getEntreprise());
        c.setType(offre.getType());
        c.setPlaces(offre.getPlaces());
        c.setCalculeLe(LocalDateTime.now().format(FORMAT));
        c.setLignes(lignes);
        return c;
    }

    /** Toutes les offres avec le score de l'étudiant : compatibles d'abord, éliminées à la fin. */
    public List<OffreScoreDTO> offresPourEtudiant(Long etudiantId) {
        Etudiant e = source.etudiant(etudiantId);
        if (e == null) throw new ApiException(404, "Étudiant " + etudiantId + " introuvable.");
        List<Competence> competences = source.competences();
        List<Note> notes = source.notes(etudiantId);
        List<LangueEtudiant> langues = source.langues(etudiantId);
        List<CertificatEtudiant> certificats = source.certificats(etudiantId);

        List<OffreScoreDTO> liste = new ArrayList<>();
        for (Offre o : source.offres()) {
            ScoreDTO s = score.calculerScore(demande(o, competences, notes, langues, certificats));
            OffreScoreDTO d = new OffreScoreDTO();
            d.setOffreId(o.getId());
            d.setReference(o.getReference());
            d.setTitre(o.getTitre());
            d.setEntreprise(o.getEntreprise());
            d.setType(o.getType());
            d.setScore(s.getScore());
            d.setIncomplet(s.isIncomplet());
            d.setElimine(s.isElimine());
            d.setMotif(s.getMotif());
            d.setCompatible(!s.isElimine() && s.getScore() >= SEUIL_DECISION);
            liste.add(d);
        }
        liste.sort(Comparator.comparing(OffreScoreDTO::isElimine)
                .thenComparing(OffreScoreDTO::isCompatible, Comparator.reverseOrder())
                .thenComparing(OffreScoreDTO::getScore, Comparator.reverseOrder()));
        return liste;
    }

    /** Construit la demande SOAP : pourcentages du profil, niveau dans la langue de l'offre, bonus obtenus. */
    DemandeScoreDTO demande(Offre offre, List<Competence> competences, List<Note> notes,
                            List<LangueEtudiant> langues, List<CertificatEtudiant> certificats) {
        Map<String, CompetenceDTO> profil = CompetenceMetier.calculerProfil(competences, notes).stream()
                .collect(Collectors.toMap(CompetenceDTO::getCode, c -> c));
        DemandeScoreDTO d = new DemandeScoreDTO();
        d.setTypeOffre(offre.getType());
        d.setNiveauRequis(offre.getNiveauMin());
        if (offre.getLangue() != null) {
            langues.stream().filter(l -> Validation.memeLangue(l.getLangue(), offre.getLangue()))
                    .findFirst().ifPresent(l -> d.setNiveauEtudiant(l.getNiveau()));
        }
        for (Critere c : offre.getCriteres()) {
            CompetenceDTO p = profil.get(c.getCompetence().getCode());
            d.getCriteres().add(new CritereScoreDTO(c.getCompetence().getCode(), c.getPoids(),
                    p == null ? null : p.getPourcentage(), c.getCompetence().isTransversale()));
        }
        Set<Long> possedes = certificats.stream().map(ce -> ce.getCertificat().getId()).collect(Collectors.toSet());
        for (OffreCertificat b : offre.getBonus()) {
            if (possedes.contains(b.getCertificat().getId())) d.getBonusObtenus().add(b.getBonus());
        }
        return d;
    }

    /** Moyenne générale officielle (SOAP calculerMoyenne), utilisée seulement pour départager une égalité. */
    private double moyenne(Long etudiantId) {
        List<Note> notes = source.notes(etudiantId);
        if (notes.isEmpty()) return 0;
        try {
            return calcul.calculer(source.etudiant(etudiantId), notes).getMoyenne();
        } catch (ApiException e) {
            if (e.getStatus() == 422) return 0;
            throw e;
        }
    }
}
