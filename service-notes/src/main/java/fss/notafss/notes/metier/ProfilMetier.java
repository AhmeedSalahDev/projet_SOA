package fss.notafss.notes.metier;

import fss.notafss.notes.dao.CertificatDAO;
import fss.notafss.notes.dao.CertificatEtudiantDAO;
import fss.notafss.notes.dao.CompetenceDAO;
import fss.notafss.notes.dao.EtudiantDAO;
import fss.notafss.notes.dao.LangueDAO;
import fss.notafss.notes.dao.NoteDAO;
import fss.notafss.notes.dto.CertificatDTO;
import fss.notafss.notes.dto.CertificatRequest;
import fss.notafss.notes.dto.CompetenceDTO;
import fss.notafss.notes.dto.LangueDTO;
import fss.notafss.notes.dto.LangueRequest;
import fss.notafss.notes.dto.ProfilDTO;
import fss.notafss.notes.exception.ApiException;
import fss.notafss.notes.model.Certificat;
import fss.notafss.notes.model.CertificatEtudiant;
import fss.notafss.notes.model.Etudiant;
import fss.notafss.notes.model.LangueEtudiant;

import java.time.Year;
import java.util.List;

/** Profil d'employabilité : compétences calculées, langues et certificats de l'étudiant. */
public class ProfilMetier {

    private final EtudiantDAO etudiants;
    private final NoteDAO notes;
    private final CompetenceDAO competences;
    private final LangueDAO langues;
    private final CertificatDAO certificats;
    private final CertificatEtudiantDAO certificatsEtudiant;

    public ProfilMetier() {
        this(new EtudiantDAO(), new NoteDAO(), new CompetenceDAO(), new LangueDAO(), new CertificatDAO(),
                new CertificatEtudiantDAO());
    }

    public ProfilMetier(EtudiantDAO etudiants, NoteDAO notes, CompetenceDAO competences, LangueDAO langues,
                        CertificatDAO certificats, CertificatEtudiantDAO certificatsEtudiant) {
        this.etudiants = etudiants;
        this.notes = notes;
        this.competences = competences;
        this.langues = langues;
        this.certificats = certificats;
        this.certificatsEtudiant = certificatsEtudiant;
    }

    private Etudiant etudiant(Long id) {
        Etudiant e = etudiants.findById(id);
        if (e == null) throw new ApiException(404, "Étudiant " + id + " introuvable.");
        return e;
    }

    public ProfilDTO profil(Long etudiantId) {
        Etudiant e = etudiant(etudiantId);
        ProfilDTO p = new ProfilDTO();
        p.setEtudiantId(e.getId());
        p.setMatricule(e.getMatricule());
        p.setNom(e.getNom());
        p.setPrenom(e.getPrenom());
        p.setCompetences(CompetenceMetier.calculerProfil(competences.findAll(), notes.findByEtudiant(etudiantId)));
        for (LangueEtudiant l : langues.findByEtudiant(etudiantId)) {
            p.getLangues().add(new LangueDTO(l.getLangue(), l.getNiveau()));
        }
        for (CertificatEtudiant c : certificatsEtudiant.findByEtudiant(etudiantId)) {
            p.getCertificats().add(CertificatDTO.de(c.getCertificat(), c.getAnnee()));
        }
        return p;
    }

    /** Référentiel des compétences (sans pourcentage). */
    public List<CompetenceDTO> competences() {
        return CompetenceMetier.calculerProfil(competences.findAll(), List.of());
    }

    public List<CertificatDTO> certificats() {
        return certificats.findAll().stream().map(c -> CertificatDTO.de(c, null)).toList();
    }

    public LangueDTO ajouterLangue(Long etudiantId, LangueRequest r) {
        if (r == null) throw new ApiException(400, "Corps JSON manquant.");
        String langue = Validation.obligatoire("langue", r.getLangue());
        String niveau = Validation.niveauCecrl(r.getNiveau());
        Etudiant e = etudiant(etudiantId);
        boolean deja = langues.findByEtudiant(etudiantId).stream().anyMatch(l -> Validation.memeLangue(l.getLangue(), langue));
        if (deja) throw new ApiException(409, "L'étudiant a déjà un niveau en " + langue + ".");
        LangueEtudiant l = new LangueEtudiant();
        l.setEtudiant(e);
        l.setLangue(langue);
        l.setNiveau(niveau);
        langues.save(l);
        return new LangueDTO(langue, niveau);
    }

    public void supprimerLangue(Long etudiantId, String langue) {
        etudiant(etudiantId);
        if (!langues.delete(etudiantId, langue)) {
            throw new ApiException(404, "L'étudiant n'a pas de niveau en " + langue + ".");
        }
    }

    public CertificatDTO ajouterCertificat(Long etudiantId, CertificatRequest r) {
        if (r == null || r.getCertificatId() == null) throw new ApiException(400, "Le champ « certificatId » est obligatoire.");
        int max = Year.now().getValue() + 1;
        if (r.getAnnee() != null && (r.getAnnee() < 2000 || r.getAnnee() > max)) {
            throw new ApiException(400, "L'année d'obtention doit être comprise entre 2000 et " + max + ".");
        }
        Etudiant e = etudiant(etudiantId);
        Certificat c = certificats.findById(r.getCertificatId());
        if (c == null) throw new ApiException(404, "Certificat " + r.getCertificatId() + " introuvable.");
        boolean deja = certificatsEtudiant.findByEtudiant(etudiantId).stream()
                .anyMatch(x -> x.getCertificat().getId().equals(c.getId()));
        if (deja) throw new ApiException(409, "L'étudiant possède déjà le certificat " + c.getCode() + ".");
        CertificatEtudiant ce = new CertificatEtudiant();
        ce.setEtudiant(e);
        ce.setCertificat(c);
        ce.setAnnee(r.getAnnee());
        certificatsEtudiant.save(ce);
        return CertificatDTO.de(c, r.getAnnee());
    }

    public void supprimerCertificat(Long etudiantId, Long certificatId) {
        etudiant(etudiantId);
        if (!certificatsEtudiant.delete(etudiantId, certificatId)) {
            throw new ApiException(404, "L'étudiant ne possède pas le certificat " + certificatId + ".");
        }
    }
}
