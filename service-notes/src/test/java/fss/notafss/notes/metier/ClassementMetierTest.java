package fss.notafss.notes.metier;

import fss.notafss.notes.dto.ClassementDTO;
import fss.notafss.notes.dto.DemandeScoreDTO;
import fss.notafss.notes.dto.LigneClassementDTO;
import fss.notafss.notes.dto.OffreScoreDTO;
import fss.notafss.notes.dto.ResultatDTO;
import fss.notafss.notes.dto.ScoreDTO;
import fss.notafss.notes.exception.ApiException;
import fss.notafss.notes.model.Certificat;
import fss.notafss.notes.model.CertificatEtudiant;
import fss.notafss.notes.model.Competence;
import fss.notafss.notes.model.Critere;
import fss.notafss.notes.model.Etudiant;
import fss.notafss.notes.model.LangueEtudiant;
import fss.notafss.notes.model.Matiere;
import fss.notafss.notes.model.Note;
import fss.notafss.notes.model.Offre;
import fss.notafss.notes.model.OffreCertificat;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ClassementMetierTest {

    // ---------- données ----------
    static final Competence JAVA = comp(1L, "JAVA", false), ANG = comp(2L, "ANG", true);
    static final Matiere JEE = matiere("JEE302", 3, JAVA), ANGL = matiere("ANG305", 1, ANG);
    static final Certificat ORACLE = certificat(1L, "ORA-JSE17"), CCNA = certificat(2L, "CCNA");

    static Competence comp(Long id, String code, boolean t) {
        Competence c = new Competence(); c.setId(id); c.setCode(code); c.setNom(code); c.setTransversale(t); return c;
    }
    static Matiere matiere(String code, double coef, Competence c) {
        Matiere m = new Matiere(); m.setCode(code); m.setNom(code); m.setCoefficient(coef); m.setCompetence(c); c.getMatieres().add(m); return m;
    }
    static Certificat certificat(Long id, String code) {
        Certificat c = new Certificat(); c.setId(id); c.setCode(code); c.setNom(code); c.setOrganisme("x"); return c;
    }
    static Etudiant etu(long id, String matricule) {
        Etudiant e = new Etudiant(); e.setId(id); e.setMatricule(matricule); e.setNom("Nom" + id); e.setPrenom("Prenom" + id); return e;
    }
    static Offre offre(int places) {
        Offre o = new Offre(); o.setId(14L); o.setReference("OFF-2027-014"); o.setTitre("Stage Java"); o.setEntreprise("NovaSoft Sfax");
        o.setType("STAGE"); o.setPlaces(places); o.setLangue("Anglais"); o.setNiveauMin("B1");
        Critere c1 = new Critere(); c1.setOffre(o); c1.setCompetence(JAVA); c1.setPoids(90);
        Critere c2 = new Critere(); c2.setOffre(o); c2.setCompetence(ANG); c2.setPoids(10);
        o.getCriteres().add(c1); o.getCriteres().add(c2);
        OffreCertificat b = new OffreCertificat(); b.setOffre(o); b.setCertificat(ORACLE); b.setBonus(5);
        o.getBonus().add(b);
        return o;
    }

    static class FausseSource implements SourceCandidats {
        final List<Offre> offres = new ArrayList<>();
        final List<Etudiant> etudiants = new ArrayList<>();
        final Map<Long, List<Note>> notes = new HashMap<>();
        final Map<Long, List<LangueEtudiant>> langues = new HashMap<>();
        final Map<Long, List<CertificatEtudiant>> certificats = new HashMap<>();

        Etudiant ajouter(long id, String matricule, String niveauAnglais, Double noteJee) {
            Etudiant e = etu(id, matricule);
            etudiants.add(e);
            List<Note> ns = new ArrayList<>();
            if (noteJee != null) { Note n = new Note(); n.setEtudiant(e); n.setMatiere(JEE); n.setValeur(noteJee); ns.add(n); }
            notes.put(id, ns);
            List<LangueEtudiant> ls = new ArrayList<>();
            if (niveauAnglais != null) { LangueEtudiant l = new LangueEtudiant(); l.setEtudiant(e); l.setLangue("Anglais"); l.setNiveau(niveauAnglais); ls.add(l); }
            langues.put(id, ls);
            certificats.put(id, new ArrayList<>());
            return e;
        }
        @Override public Offre offre(Long id) { return offres.stream().filter(o -> o.getId().equals(id)).findFirst().orElse(null); }
        @Override public List<Offre> offres() { return offres; }
        @Override public List<Etudiant> etudiants() { return etudiants; }
        @Override public Etudiant etudiant(Long id) { return etudiants.stream().filter(e -> e.getId().equals(id)).findFirst().orElse(null); }
        @Override public List<Note> notes(Long id) { return notes.getOrDefault(id, List.of()); }
        @Override public List<Competence> competences() { return List.of(JAVA, ANG); }
        @Override public List<LangueEtudiant> langues(Long id) { return langues.getOrDefault(id, List.of()); }
        @Override public List<CertificatEtudiant> certificats(Long id) { return certificats.getOrDefault(id, List.of()); }
    }

    /** Faux service Calcul : renvoie les scores dans l'ordre des appels ; un score négatif = éliminé. */
    static class FauxScore implements ScoreGateway {
        final List<Double> scores; int i = 0;
        final List<DemandeScoreDTO> demandes = new ArrayList<>();
        FauxScore(Double... scores) { this.scores = List.of(scores); }
        @Override public ScoreDTO calculerScore(DemandeScoreDTO d) {
            demandes.add(d);
            double s = scores.get(i++ % scores.size());
            ScoreDTO r = new ScoreDTO();
            if (s < 0) { r.setElimine(true); r.setMotif("Langue < B1"); r.setScore(0); }
            else { r.setScore(s); r.setBase(s); }
            r.setIncomplet(d.getCriteres().stream().anyMatch(c -> c.getPourcentage() == null && !c.isTransversale()));
            return r;
        }
    }

    static CalculGateway moyennes(Map<String, Double> parMatricule) {
        return (e, notes) -> { ResultatDTO r = new ResultatDTO(); r.setMoyenne(parMatricule.getOrDefault(e.getMatricule(), 10.0)); return r; };
    }

    final FausseSource src = new FausseSource();

    static List<String> decisions(ClassementDTO c) {
        return c.getLignes().stream().map(LigneClassementDTO::getDecision).toList();
    }
    static List<String> matricules(ClassementDTO c) {
        return c.getLignes().stream().map(LigneClassementDTO::getMatricule).toList();
    }

    @Test
    void ordreEtDecisions_offrePhare() {
        src.offres.add(offre(2));
        src.ajouter(5, "21301005", "A2", 7.0);
        src.ajouter(3, "21301003", "B1", 11.0);
        src.ajouter(1, "21301001", "B2", 16.0);
        src.ajouter(4, "21301004", "B1", 11.0);
        src.ajouter(2, "21301002", "B2", 13.0);
        ClassementMetier m = new ClassementMetier(src, new FauxScore(-1.0, 68.9, 88.4, 61.0, 81.2), moyennes(Map.of()));
        ClassementDTO c = m.classement(14L);
        assertEquals(List.of("21301001", "21301002", "21301003", "21301004", "21301005"), matricules(c));
        assertEquals(List.of("RETENU", "RETENU", "LISTE_ATTENTE", "LISTE_ATTENTE", "ELIMINE"), decisions(c));
        assertEquals(List.of(1, 2, 3, 4, 5), c.getLignes().stream().map(LigneClassementDTO::getRang).toList());
        assertEquals("OFF-2027-014", c.getReference());
        assertEquals("Langue < B1", c.getLignes().get(4).getMotif());
        assertNotNull(c.getCalculeLe());
    }

    @Test
    void scoreSousSeuil_nonRetenuMemeAvecPlaces() {
        src.offres.add(offre(3));
        src.ajouter(1, "21301001", "B2", 16.0);
        src.ajouter(2, "21301002", "B2", 9.0);
        ClassementDTO c = new ClassementMetier(src, new FauxScore(70.0, 40.0), moyennes(Map.of())).classement(14L);
        assertEquals(List.of("RETENU", "NON_RETENU"), decisions(c));
    }

    @Test
    void elimineNePrendPasDePlace() {
        src.offres.add(offre(1));
        src.ajouter(1, "21301001", "A1", 18.0);
        src.ajouter(2, "21301002", "B2", 12.0);
        ClassementDTO c = new ClassementMetier(src, new FauxScore(-1.0, 60.0), moyennes(Map.of())).classement(14L);
        assertEquals(List.of("21301002", "21301001"), matricules(c));
        assertEquals(List.of("RETENU", "ELIMINE"), decisions(c));
    }

    @Test
    void egalite_departageParMoyenne() {
        src.offres.add(offre(1));
        src.ajouter(1, "21301001", "B2", 14.0);
        src.ajouter(2, "21301002", "B2", 14.0);
        ClassementDTO c = new ClassementMetier(src, new FauxScore(75.0, 75.0),
                moyennes(Map.of("21301001", 12.5, "21301002", 14.2))).classement(14L);
        assertEquals(List.of("21301002", "21301001"), matricules(c));
        assertEquals(List.of("RETENU", "LISTE_ATTENTE"), decisions(c));
    }

    @Test
    void egaliteMoyenne_departageParMatricule() {
        src.offres.add(offre(2));
        src.ajouter(2, "21301009", "B2", 14.0);
        src.ajouter(1, "21301003", "B2", 14.0);
        ClassementDTO c = new ClassementMetier(src, new FauxScore(75.0, 75.0), moyennes(Map.of())).classement(14L);
        assertEquals(List.of("21301003", "21301009"), matricules(c));
    }

    @Test
    void demande_contientProfilLangueEtBonus() {
        src.offres.add(offre(2));
        Etudiant e = src.ajouter(1, "21301001", "B2", 16.0);
        CertificatEtudiant ce1 = new CertificatEtudiant(); ce1.setEtudiant(e); ce1.setCertificat(ORACLE);
        CertificatEtudiant ce2 = new CertificatEtudiant(); ce2.setEtudiant(e); ce2.setCertificat(CCNA);
        src.certificats.get(1L).addAll(List.of(ce1, ce2));
        FauxScore score = new FauxScore(80.0);
        new ClassementMetier(src, score, moyennes(Map.of())).classement(14L);
        DemandeScoreDTO d = score.demandes.get(0);
        assertEquals("STAGE", d.getTypeOffre());
        assertEquals("B1", d.getNiveauRequis());
        assertEquals("B2", d.getNiveauEtudiant());
        assertEquals(2, d.getCriteres().size());
        assertEquals(80.0, d.getCriteres().get(0).getPourcentage());
        assertEquals(90, d.getCriteres().get(0).getPoids());
        assertTrue(d.getCriteres().get(1).isTransversale());
        assertNull(d.getCriteres().get(1).getPourcentage()); // pas de note d'anglais
        assertEquals(List.of(5.0), d.getBonusObtenus()); // CCNA n'est pas valorisé par l'offre
    }

    @Test
    void etudiantSansNotes_incomplet() {
        src.offres.add(offre(2));
        src.ajouter(1, "21301001", "B2", null);
        ClassementDTO c = new ClassementMetier(src, new FauxScore(0.0), moyennes(Map.of())).classement(14L);
        LigneClassementDTO l = c.getLignes().get(0);
        assertTrue(l.isIncomplet());
        assertEquals("NON_RETENU", l.getDecision());
    }

    @Test
    void langueInsensibleCasse() {
        src.offres.add(offre(2));
        src.ajouter(1, "21301001", null, 16.0);
        LangueEtudiant l = new LangueEtudiant(); l.setLangue(" anglais "); l.setNiveau("C1");
        src.langues.get(1L).add(l);
        FauxScore score = new FauxScore(80.0);
        new ClassementMetier(src, score, moyennes(Map.of())).classement(14L);
        assertEquals("C1", score.demandes.get(0).getNiveauEtudiant());
    }

    @Test
    void calculIndisponible_503() {
        src.offres.add(offre(2));
        src.ajouter(1, "21301001", "B2", 16.0);
        ScoreGateway enPanne = d -> { throw new ApiException(503, "Service Calcul indisponible (…)"); };
        ApiException e = assertThrows(ApiException.class, () -> new ClassementMetier(src, enPanne, moyennes(Map.of())).classement(14L));
        assertEquals(503, e.getStatus());
    }

    @Test
    void offreInconnue_404() {
        assertEquals(404, assertThrows(ApiException.class,
                () -> new ClassementMetier(src, new FauxScore(1.0), moyennes(Map.of())).classement(99L)).getStatus());
    }

    @Test
    void offresPourEtudiant_compatiblesPuisEliminees() {
        Offre a = offre(2); a.setId(1L); a.setReference("OFF-2027-001");
        Offre b = offre(2); b.setId(2L); b.setReference("OFF-2027-002");
        Offre c = offre(2); c.setId(3L); c.setReference("OFF-2027-003");
        src.offres.addAll(List.of(a, b, c));
        src.ajouter(1, "21301001", "B2", 16.0);
        List<OffreScoreDTO> l = new ClassementMetier(src, new FauxScore(-1.0, 45.0, 72.0), moyennes(Map.of())).offresPourEtudiant(1L);
        assertEquals(List.of("OFF-2027-003", "OFF-2027-002", "OFF-2027-001"), l.stream().map(OffreScoreDTO::getReference).toList());
        assertTrue(l.get(0).isCompatible());
        assertFalse(l.get(1).isCompatible());
        assertTrue(l.get(2).isElimine());
        assertEquals(404, assertThrows(ApiException.class,
                () -> new ClassementMetier(src, new FauxScore(1.0), moyennes(Map.of())).offresPourEtudiant(9L)).getStatus());
    }
}
