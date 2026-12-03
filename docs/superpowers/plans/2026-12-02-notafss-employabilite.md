# NotaFSS Employabilité — Plan de réalisation

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal :** ajouter à NotaFSS les profils de compétences, langues, certificats, offres de stage/emploi avec critères pondérés et classement des candidats, réparti sur les 3 services existants, avec une IHM refaite (direction B · Campus clair), un deck et un script vidéo mis à jour.

**Architecture :** Notes (REST + JPA/MySQL) porte les nouvelles données, le profil et le classement ; Calcul (SOAP) reçoit l'opération `calculerScore`, seule source du score ; Relevés (REST + JAXB/XSD/XPath) produit le CV XML en lisant l'API Notes. Aucun nouveau service.

**Tech Stack :** identique au projet : Java 17+, Jakarta XML WS 4.0.2 / JAXB 4, Jersey 3.1.11 + JSON-B, Hibernate 6.4.4, MySQL/MariaDB (XAMPP), Tomcat 10.1/11, HTML/CSS/JS sans framework, PptxGenJS, Playwright pour les captures.

**Spec :** `docs/superpowers/specs/2026-12-02-notafss-employabilite-design.md`

## Global Constraints

- Toutes les contraintes du plan `2026-11-29-notafss.md` restent valables (couches `model/metier/service/serveur/dao/dto/exception`, namespace et URL SOAP, contextes Tomcat, erreurs JSON `{"status","erreur","message"}`, UTF-8, Relevés sans accès MySQL).
- Niveaux CECRL dans l'ordre `A1 < A2 < B1 < B2 < C1 < C2` ; tout autre libellé est invalide.
- Types d'offre : `STAGE`, `EMPLOI` uniquement.
- Poids d'un critère ∈ [1,100] entiers, somme des poids d'une offre = 100 exactement ; bonus de certificat ∈ [0,10].
- Pourcentages de compétence et scores arrondis à 1 décimale (HALF_UP sur `BigDecimal.valueOf`).
- Score = min(100, base + bonus) ; seuil de décision `SEUIL_DECISION = 50.0`.
- Décisions : `RETENU`, `LISTE_ATTENTE`, `NON_RETENU`, `ELIMINE` ; motif d'élimination : `"Langue < " + niveauRequis` (ex. `Langue < B1`).
- Le score n'est calculé que par le service Calcul (SOAP). Les services Notes/Relevés ne recalculent jamais un score.
- Les 37 tests existants et `XmlDemo` restent verts à chaque tâche.
- Identité IHM B : navy `#0f1830` (barre latérale), fond `#f3f6fb`, cartes `#ffffff`, action `#0f9f6e`, or `#f59e0b`, SOAP `#8b5cf6`, XML `#06b6d4`, REST `#10b981` ; titres Space Grotesk, texte Inter, chiffres/matricules JetBrains Mono (avec polices de repli).
- Entreprises du jeu de test fictives (ex. « NovaSoft Sfax »).
- Commandes de test (environnement sans Maven Central) : `S=/tmp/claude-0/-home-claude/dc0ac1f4-42a7-5e2b-adbb-4397142a716a/scratchpad` ; `$S/verify.sh <module> [classpath-proxy]` compile et lance les `*Test` ; le proxy SOAP de substitution est compilé dans `$S/proxystub/cls`.

## Review Focus

- Offre STAGE dont tous les critères sont transversaux → SOAP Fault « aucun critère non transversal » (422), pas de division par zéro (test `CalculScoreTest.stageToutTransversal_fault`, Task 2).
- Étudiant sans aucune note dans un classement → score 0, `incomplet=true`, décision `NON_RETENU`, pas de 404 (test `ClassementMetierTest.etudiantSansNotes_incomplet`, Task 5).
- Langue de l'étudiant saisie « anglais » pour une offre en « Anglais » → reconnue (comparaison insensible à la casse et aux espaces) (test `ClassementMetierTest.langueInsensibleCasse`, Task 5).
- Service Calcul arrêté pendant un classement → 503 JSON et message clair dans l'IHM (test `ClassementMetierTest.calculIndisponible_503`, Task 5 ; capture 503, Task 8).
- Modification d'une offre (PUT) qui remplace ses critères → anciens critères supprimés avant insertion, pas de violation d'unicité (test `OffreMetierTest.modifier_remplaceCriteres`, Task 5 ; `OffreDAO.update` vide les collections et fait `flush()` avant d'ajouter).

---

### Task 1 : Base de données — schéma et jeu de test

**Files :**
- Modify : `database/notafss.sql`
- Modify : `tests/verifier_deploiement.sh`

**Interfaces :**
- Produces : tables `competences(id, code CHAR(4) UNIQUE, nom, transversale BOOLEAN)` ; `matieres.competence_id` (FK NULL) ; `langues_etudiant(id, etudiant_id FK CASCADE, langue, niveau ENUM CECRL, UNIQUE(etudiant_id, langue))` ; `certificats(id, code VARCHAR(12) UNIQUE, nom, organisme)` ; `certificats_etudiant(id, etudiant_id FK CASCADE, certificat_id FK CASCADE, annee SMALLINT, UNIQUE(etudiant_id, certificat_id))` ; `offres(id, reference CHAR(12) UNIQUE, titre, entreprise, type ENUM('STAGE','EMPLOI'), places INT CHECK ≥1, langue NULL, niveau_min ENUM NULL)` ; `criteres(id, offre_id FK CASCADE, competence_id FK, poids INT CHECK 1..100, UNIQUE(offre_id, competence_id))` ; `offre_certificats(id, offre_id FK CASCADE, certificat_id FK CASCADE, bonus DOUBLE CHECK 0..10, UNIQUE(offre_id, certificat_id))`.
- Clés techniques `id` partout (au lieu des clés composées de la spec) pour des entités JPA simples ; l'unicité de la spec est gardée par `UNIQUE`.

- [ ] **Step 1 : test de cohérence (RED)** — ajouter à `tests/verifier_deploiement.sh` des contrôles `grep`/python : présence des 7 nouvelles tables, de `PRG201`, des 7 codes de compétence `JAVA XML BD RES GL C ANG` avec `ANG` transversale, des 3 offres, et pour chaque offre somme des poids = 100 (extraction par python des `INSERT INTO criteres`).
- [ ] **Step 2 :** `bash tests/verifier_deploiement.sh` → Expected : FAIL sur les nouveaux contrôles.
- [ ] **Step 3 : écrire le schéma et le jeu de test** dans `notafss.sql` (après les tables existantes ; `competences` créée avant `matieres`). Données qui doivent produire, pour `OFF-2027-014` (STAGE, NovaSoft Sfax, 2 places, Anglais ≥ B1, critères JAVA 35 / XML 30 / BD 15 / GL 10 / ANG 10, bonus certificat `ORA-JSE17` +5) : Essafi et Salah `RETENU`, Trabelsi `LISTE_ATTENTE`, Gharbi `incomplet` (pas de note GLO306), Karray `ELIMINE` (Anglais A2). Matière `PRG201 « Programmation C »` coef 2 avec notes pour les 5 étudiants. Offres 2 : `OFF-2027-021` EMPLOI « Développeur back-end Java » (avec ANG compté, Anglais ≥ B2, bonus certificats) ; 3 : `OFF-2027-030` STAGE « Réseaux et systèmes » (RES, C).
- [ ] **Step 4 :** `bash tests/verifier_deploiement.sh` → Expected : tous les contrôles OK.
- [ ] **Step 5 :** commit `feat(bd): compétences, langues, certificats et offres`.

### Task 2 : Service Calcul — opération SOAP `calculerScore`

**Files :**
- Create : `service-calcul/src/main/java/fss/notafss/calcul/model/{DemandeScore, CritereScore, ResultatScore, DetailCritere}.java`, `metier/CalculScore.java`, `exception/CriteresInvalidesException.java`
- Modify : `service/ICalculWS.java`, `service/CalculWS.java`
- Test : `service-calcul/src/test/java/fss/notafss/calcul/metier/CalculScoreTest.java`

**Interfaces :**
- Produces (JAXB, `@XmlAccessorType(FIELD)`, `@XmlType(propOrder)`) :
  - `DemandeScore { String typeOffre; String niveauRequis; String niveauEtudiant; List<CritereScore> criteres; List<Double> bonusObtenus; }`
  - `CritereScore { String competence; int poids; Double pourcentage; boolean transversale; }`
  - `DetailCritere { String competence; int poids; double poidsEffectif; Double pourcentage; double contribution; boolean retire; }`
  - `ResultatScore @XmlRootElement(name="resultatScore") { double score; double base; double bonus; boolean incomplet; boolean elimine; String motif; List<DetailCritere> details; }`
- `CalculScore.calculerScore(DemandeScore d) throws CriteresInvalidesException` ; `static int rangNiveau(String niveau)` → 1..6, 0 pour null.
- SEI : `@WebMethod(operationName="calculerScore") @WebResult(name="resultat") ResultatScore calculerScore(@WebParam(name="demande") DemandeScore demande) throws CriteresInvalidesException` ; `@WebFault(name="CriteresInvalides")`.

- [ ] **Step 1 : tests** (`d(type, requis, etu, bonus..., criteres...)` est un utilitaire du test) — demande de référence R : STAGE, requis B1, étudiant B2, bonus [5], critères JAVA 35/80, XML 30/85, BD 15/75, GL 10/80, ANG 10/90 transversale.
```java
@Test void stage_retireTransversalEtRenormalise() { var r = s.calculerScore(R); assertEquals(80.8, r.getBase()); assertEquals(85.8, r.getScore());
  var ang = detail(r,"ANG"); assertTrue(ang.isRetire()); assertEquals(0.0, ang.getContribution()); assertEquals(38.9, detail(r,"JAVA").getPoidsEffectif()); }
@Test void emploi_toutCompte() { var r = s.calculerScore(R.avecType("EMPLOI")); assertEquals(81.8, r.getBase()); assertEquals(86.8, r.getScore()); }
@Test void bonusPlafonneA100() { /* tous les % à 100, bonus [5,5] */ assertEquals(100.0, r.getScore()); }
@Test void langueInferieure_elimine() { var r = s.calculerScore(R.avecNiveauEtudiant("A2")); assertTrue(r.isElimine()); assertEquals(0.0, r.getScore()); assertEquals("Langue < B1", r.getMotif()); }
@Test void langueAbsente_elimine() { assertTrue(s.calculerScore(R.avecNiveauEtudiant(null)).isElimine()); }
@Test void langueEgale_nonElimine() { assertFalse(s.calculerScore(R.avecNiveauEtudiant("B1")).isElimine()); }
@Test void sansExigenceLangue_nonElimine() { assertFalse(s.calculerScore(R.avecNiveauRequis(null).avecNiveauEtudiant(null)).isElimine()); }
@Test void competenceNonEvaluee_incompletEtZero() { /* GL pourcentage null */ assertTrue(r.isIncomplet()); assertEquals(0.0, detail(r,"GL").getContribution()); }
@Test void sommePoidsDifferenteDe100_fault() { assertThrows(CriteresInvalidesException.class, ...); }  // 35/30/15/10 seuls = 90
@Test void poidsHorsBornes_fault() {...}            // poids 0
@Test void pourcentageHorsBornes_fault() {...}      // 120
@Test void typeInconnu_fault() {...}                // "CDD"
@Test void niveauInconnu_fault() {...}              // "D1"
@Test void criteresVides_fault() {...}
@Test void stageToutTransversal_fault() {...}       // un seul critère ANG 100 transversal, STAGE
```
- [ ] **Step 2 :** `$S/verify.sh /home/claude/NotaFSS/service-calcul` → Expected : COMPILATION TESTS: ECHEC (classes absentes).
- [ ] **Step 3 :** implémenter les modèles, `CalculScore` (ordre des étapes de la spec §6 : validation → seuil de langue → règle de type → base → bonus/plafond ; `poidsEffectif = poids × 100 / Σpoids retenus`, arrondi 1 décimale pour l'affichage ; base calculée sans arrondi intermédiaire puis arrondie), l'exception, et l'opération dans SEI + impl.
- [ ] **Step 4 :** `$S/verify.sh /home/claude/NotaFSS/service-calcul` → Expected : `Tests: 23 passés, 0 échoués` (8 + 15).
- [ ] **Step 5 :** commit `feat(calcul): opération SOAP calculerScore`.

### Task 3 : Proxy client et passerelle de score côté Notes

**Files :**
- Modify : `$S/proxystub/src/fss/notafss/client/calcul/proxy/ICalculWS.java` ; Create dans le même dossier : `DemandeScore`, `CritereScore`, `ResultatScore`, `DetailCritere`, `CriteresInvalidesException_Exception` (forme wsimport : getters/setters, listes via `getCriteres()` / `getBonusObtenus()` / `getDetails()`), recompiler vers `$S/proxystub/cls`.
- Create : `service-notes/src/main/java/fss/notafss/notes/metier/ScoreGateway.java`, `dto/{DemandeScoreDTO, CritereScoreDTO, ScoreDTO, DetailCritereDTO}.java`
- Modify : `service-notes/.../metier/SoapCalculGateway.java` (implémente aussi `ScoreGateway`)
- Modify : `client-calcul/src/main/java/fss/notafss/client/calcul/ClientConsole.java` (démo `calculerScore` normale + faute)
- Test : `service-notes/src/test/java/fss/notafss/notes/metier/SoapCalculGatewayTest.java`

**Interfaces :**
- Consumes : contrat SOAP de la Task 2.
- Produces : `@FunctionalInterface interface ScoreGateway { ScoreDTO calculerScore(DemandeScoreDTO demande); }` (interface séparée : `CalculGateway` reste fonctionnelle pour les tests existants).
  - `DemandeScoreDTO { String typeOffre; String niveauRequis; String niveauEtudiant; List<CritereScoreDTO> criteres; List<Double> bonusObtenus; }`, `CritereScoreDTO { String competence; int poids; Double pourcentage; boolean transversale; }`
  - `ScoreDTO { double score; double base; double bonus; boolean incomplet; boolean elimine; String motif; List<DetailCritereDTO> details; }`, `DetailCritereDTO` = champs de `DetailCritere`.
  - `SoapCalculGateway` : faute `CriteresInvalidesException_Exception`/`SOAPFaultException` → `ApiException(422, "Le service Calcul a refusé les critères : …")` ; autre exception → 503 « Service Calcul indisponible ».
  - Méthodes de conversion `static` package-private `versProxy(DemandeScoreDTO)` et `depuisProxy(ResultatScore)` (testables sans réseau).

- [ ] **Step 1 : tests** — `conversionAllerRetour_conserveTousLesChamps` (pourcentage `null` conservé, listes recopiées) ; `wsdlInjoignable_leve503` (gateway construite avec une URL `http://localhost:1/x?wsdl` via un constructeur package-private `SoapCalculGateway(String wsdl)`).
- [ ] **Step 2 :** `$S/verify.sh /home/claude/NotaFSS/service-notes $S/proxystub/cls` → Expected : COMPILATION TESTS: ECHEC.
- [ ] **Step 3 :** mettre à jour le stub proxy, ajouter DTO + interface, étendre `SoapCalculGateway` ; ajouter la démo dans `ClientConsole`.
- [ ] **Step 4 :** `$S/verify.sh /home/claude/NotaFSS/service-notes $S/proxystub/cls` → Expected : `Tests: 18 passés` ; `$S/verify.sh /home/claude/NotaFSS/client-calcul $S/proxystub/cls` → `COMPILATION MAIN: OK`.
- [ ] **Step 5 :** commit `feat(notes): passerelle SOAP calculerScore`.

### Task 4 : Notes — entités, DAO et profil de compétences

**Files :**
- Create : `model/{Competence, LangueEtudiant, Certificat, CertificatEtudiant}.java`, `dao/{CompetenceDAO, LangueDAO, CertificatDAO, CertificatEtudiantDAO}.java`, `dto/{ProfilDTO, CompetenceDTO, LangueDTO, LangueRequest, CertificatDTO, CertificatRequest}.java`, `metier/{CompetenceMetier, ProfilMetier}.java`
- Modify : `model/Matiere.java` (`@ManyToOne(optional=true) Competence competence`, JSON : exposer `competenceCode` seulement, pas l'entité), `metier/Validation.java`, `src/main/resources/META-INF/persistence.xml` (nouvelles classes)
- Test : `metier/CompetenceMetierTest.java`, `metier/ProfilMetierTest.java`, ajouts dans `ValidationTest.java`

**Interfaces :**
- Produces :
  - `static List<CompetenceDTO> CompetenceMetier.calculerProfil(List<Competence> competences, List<Note> notes)` — `CompetenceDTO { String code; String nom; boolean transversale; Double pourcentage; List<String> matieres; }`, `pourcentage = round1(Σ(coef×note)/Σcoef × 5)` ou `null`.
  - `ProfilMetier(EtudiantDAO, NoteDAO, CompetenceDAO, LangueDAO, CertificatDAO, CertificatEtudiantDAO)` : `ProfilDTO profil(Long etudiantId)` (404) ; `List<CompetenceDTO> competences()` (référentiel, `pourcentage` null) ; `LangueDTO ajouterLangue(Long etudiantId, LangueRequest r)` (400 niveau invalide/langue vide, 404, 409 langue déjà présente, insensible à la casse) ; `void supprimerLangue(Long etudiantId, String langue)` (404) ; `CertificatDTO ajouterCertificat(Long etudiantId, CertificatRequest r)` (404 certificat inconnu, 409 déjà obtenu, 400 année hors [2000, année courante + 1]) ; `void supprimerCertificat(Long etudiantId, Long certificatId)` (404) ; `List<CertificatDTO> certificats()`.
  - `ProfilDTO { Long etudiantId; String matricule; String nom; String prenom; List<CompetenceDTO> competences; List<LangueDTO> langues; List<CertificatDTO> certificats; }`, `LangueDTO { String langue; String niveau; }`, `LangueRequest { String langue; String niveau; }`, `CertificatDTO { Long id; String code; String nom; String organisme; Integer annee; }`, `CertificatRequest { Long certificatId; Integer annee; }`.
  - `Validation.niveauCecrl(String)` (400 si hors liste) ; `static boolean memeLangue(String a, String b)` (trim + `equalsIgnoreCase`).
  - DAO : `CompetenceDAO.findAll()` (avec matières), `LangueDAO.findByEtudiant(Long)`, `save`, `delete`, `CertificatDAO.findAll()`, `findById(Long)`, `CertificatEtudiantDAO.findByEtudiant(Long)`, `save`, `delete`.

- [ ] **Step 1 : tests** — `CompetenceMetierTest` : `uneMatiere_pourcentage` (JEE302 coef 3 note 16 → 80.0) ; `deuxMatieres_ponderees` (coef 3 note 12 + coef 1 note 16 → 65.0) ; `sansNote_nonEvaluee` (null) ; `arrondiUneDecimale` (coef 2 note 15.33 → 76.7) ; `matiereSansCompetence_ignoree`. `ProfilMetierTest` (faux DAO par sous-classes, comme `ResultatMetierTest`) : `profil_etudiantInconnu_404`, `ajouterLangue_doublonCasseDifferente_409`, `ajouterLangue_niveauInvalide_400`, `ajouterCertificat_inconnu_404`, `ajouterCertificat_doublon_409`, `supprimerLangue_absente_404`. `ValidationTest` : `niveauCecrl_valides` (les 6), `niveauCecrl_invalide_400` (« B3 », « »).
- [ ] **Step 2 :** `$S/verify.sh /home/claude/NotaFSS/service-notes $S/proxystub/cls` → Expected : COMPILATION TESTS: ECHEC.
- [ ] **Step 3 :** implémenter entités (noms de tables/colonnes de la Task 1), DAO (mêmes patrons que `NoteDAO`), métiers, validation.
- [ ] **Step 4 :** même commande → Expected : `Tests: 31 passés, 0 échoués`.
- [ ] **Step 5 :** commit `feat(notes): profil de compétences, langues et certificats`.

### Task 5 : Notes — offres, classement et offres pour un étudiant

**Files :**
- Create : `model/{Offre, Critere, OffreCertificat}.java`, `dao/OffreDAO.java`, `dto/{OffreDTO, OffreRequest, CritereDTO, BonusDTO, ClassementDTO, LigneClassementDTO, OffreScoreDTO}.java`, `metier/{OffreMetier, ClassementMetier, SourceCandidats, JpaSourceCandidats}.java`
- Modify : `persistence.xml`
- Test : `metier/OffreMetierTest.java`, `metier/ClassementMetierTest.java`

**Interfaces :**
- Consumes : `ScoreGateway`, DTO de score (Task 3) ; `CompetenceMetier.calculerProfil`, `Validation.memeLangue`, entités et DAO (Task 4) ; `CalculGateway.calculer(...).getMoyenne()` pour le départage.
- Produces :
  - `Offre { Long id; String reference; String titre; String entreprise; String type; int places; String langue; String niveauMin; List<Critere> criteres (OneToMany cascade ALL, orphanRemoval); List<OffreCertificat> bonus (idem) }`, `Critere { id; Offre offre; Competence competence; int poids }`, `OffreCertificat { id; Offre offre; Certificat certificat; double bonus }`.
  - `OffreRequest { String reference; String titre; String entreprise; String type; Integer places; String langue; String niveauMin; List<CritereDTO> criteres; List<BonusDTO> bonus; }`, `CritereDTO { String competence; int poids; Boolean transversale }`, `BonusDTO { Long certificatId; String code; double bonus }`, `OffreDTO` = champs de la requête + `id`.
  - `OffreMetier(OffreDAO, CompetenceDAO, CertificatDAO)` : `lister()`, `trouver(Long)` (404), `creer(OffreRequest)` (400 : référence `OFF-\d{4}-\d{3}`, titre/entreprise vides, type, places < 1, niveau invalide, niveau sans langue, poids hors [1,100], compétence inconnue ou en double, bonus hors [0,10], certificat inconnu ; 422 : somme des poids ≠ 100 ; 409 : référence existante), `modifier(Long, OffreRequest)` (mêmes règles + 404), `supprimer(Long)` (404).
  - `interface SourceCandidats { Offre offre(Long id); List<Offre> offres(); List<Etudiant> etudiants(); Etudiant etudiant(Long id); List<Note> notes(Long etudiantId); List<Competence> competences(); List<LangueEtudiant> langues(Long etudiantId); List<CertificatEtudiant> certificats(Long etudiantId); }` ; `JpaSourceCandidats` délègue aux DAO.
  - `ClassementMetier(SourceCandidats, ScoreGateway, CalculGateway)` ; `static final double SEUIL_DECISION = 50.0` ; `ClassementDTO classement(Long offreId)` (404 offre) ; `List<OffreScoreDTO> offresPourEtudiant(Long etudiantId)` (404 étudiant) ; `DemandeScoreDTO demande(Offre, List<Competence>, List<Note>, List<LangueEtudiant>, List<CertificatEtudiant>)` package-private.
  - `ClassementDTO { Long offreId; String reference; String titre; String entreprise; String type; int places; String calculeLe; List<LigneClassementDTO> lignes; }`, `LigneClassementDTO { int rang; Long etudiantId; String matricule; String nom; String prenom; double score; double base; double bonus; boolean incomplet; boolean elimine; String motif; String decision; List<DetailCritereDTO> details; }`, `OffreScoreDTO { Long offreId; String reference; String titre; String entreprise; String type; double score; boolean incomplet; boolean elimine; String motif; boolean compatible; }` (`compatible = !elimine && score ≥ 50`).
  - Ordre du classement : non éliminés par score décroissant, puis moyenne générale (via `CalculGateway`, demandée seulement en cas d'égalité de score), puis matricule croissant ; éliminés à la fin (même départage). Décisions : `ELIMINE` ; sinon `RETENU` tant que places restantes et score ≥ 50 ; sinon `LISTE_ATTENTE` si ≥ 50 ; sinon `NON_RETENU`. Offres pour un étudiant : compatibles d'abord, puis par score décroissant, éliminées à la fin.
  - `OffreDAO.update(Offre)` : charger l'offre gérée, vider `criteres` et `bonus`, `em.flush()`, puis ajouter les nouveaux.

- [ ] **Step 1 : tests** — `OffreMetierTest` (faux DAO) : `creer_valide` ; `sommePoids90_422` ; `poidsZero_400` ; `competenceEnDouble_400` ; `competenceInconnue_400` ; `referenceMalFormee_400` ; `referenceExistante_409` ; `niveauSansLangue_400` ; `bonusHorsBornes_400` ; `modifier_remplaceCriteres` (après modification, l'offre ne contient que les nouveaux critères) ; `supprimer_inconnue_404`. `ClassementMetierTest` (faux `SourceCandidats`, `ScoreGateway` factice renvoyant des scores fixés par matricule et enregistrant les demandes reçues) : `ordreEtDecisions_offrePhare` (places 2, scores 88.4/81.2/68.9/61.0 + éliminé → RETENU, RETENU, LISTE_ATTENTE, LISTE_ATTENTE, ELIMINE, rangs 1..5) ; `scoreSousSeuil_nonRetenuMemeAvecPlaces` ; `elimineNePrendPasDePlace` ; `egalite_departageParMoyenne` ; `egaliteMoyenne_departageParMatricule` ; `demande_contientProfilLangueEtBonus` (pourcentages du profil, niveau de la langue de l'offre, seuls les bonus des certificats possédés) ; `etudiantSansNotes_incomplet` ; `langueInsensibleCasse` ; `calculIndisponible_503` ; `offreInconnue_404` ; `offresPourEtudiant_compatiblesPuisEliminees`.
- [ ] **Step 2 :** `$S/verify.sh /home/claude/NotaFSS/service-notes $S/proxystub/cls` → Expected : COMPILATION TESTS: ECHEC.
- [ ] **Step 3 :** implémenter entités, DAO, DTO, `OffreMetier`, `SourceCandidats`/`JpaSourceCandidats`, `ClassementMetier`.
- [ ] **Step 4 :** même commande → Expected : `Tests: 53 passés, 0 échoués`.
- [ ] **Step 5 :** commit `feat(notes): offres et classement des candidats via SOAP`.

### Task 6 : Notes — ressources REST

**Files :**
- Create : `service/{CompetenceResource, CertificatResource, OffreResource}.java`
- Modify : `service/EtudiantResource.java` (sous-ressources `/{id}/competences`, `/{id}/langues[/{langue}]`, `/{id}/certificats[/{certId}]`, `/{id}/offres`)
- Test : `service/RoutesTest.java`

**Interfaces :**
- Consumes : `ProfilMetier`, `OffreMetier`, `ClassementMetier` (construits avec `JpaSourceCandidats` et `new SoapCalculGateway()`).
- Produces : les routes du tableau §7 de la spec, JSON ; `POST` → 201 + `Location` ; `DELETE` → 204 ; `GET /api/offres/{id}/classement` → `ClassementDTO`.

- [ ] **Step 1 : test** — `RoutesTest` inspecte par réflexion les annotations JAX-RS et vérifie la présence exacte des 16 couples (verbe, chemin) de la spec §7 (ex. `GET /offres/{id: \\d+}/classement`, `DELETE /etudiants/{id: \\d+}/langues/{langue}`), et que chaque `POST` renvoie un `Response`.
- [ ] **Step 2 :** `$S/verify.sh /home/claude/NotaFSS/service-notes $S/proxystub/cls` → Expected : échec de `RoutesTest`.
- [ ] **Step 3 :** implémenter les ressources (mêmes patrons que `EtudiantResource`/`NoteResource`).
- [ ] **Step 4 :** même commande → Expected : `Tests: 54 passés, 0 échoués`.
- [ ] **Step 5 :** commit `feat(notes): API REST compétences, offres et classement`.

### Task 7 : Relevés — CV XML (JAXB, XSD, XPath) et dossier `xml/`

**Files :**
- Create : `service-releves/src/main/java/fss/notafss/releves/model/{Cv, CompetenceCv, LangueCv, CertificatCv}.java`, `client/SourceProfil.java`, `dto/{ProfilNotes, CompetenceNotes, LangueNotes, CertificatNotes}.java`, `metier/{CvMetier, XmlCv}.java`, `service/CvResource.java`, `src/main/resources/cv.xsd`
- Modify : `client/NotesClient.java` (implémente `SourceProfil` : `GET {NOTES_URL}/api/etudiants/{id}/competences`)
- Create : `xml/cv.xsd` (copie), `xml/cv_exemple.xml` ; Modify : `xml/XmlDemo.java`, `xml/requetes_xpath.md`
- Test : `metier/CvMetierTest.java`, `metier/CvXmlTest.java`, `src/test/resources/cv_test.xml`

**Interfaces :**
- Consumes : JSON `ProfilDTO` (Task 4) et `ResultatDTO` existant (moyenne, mention).
- Produces :
  - `interface SourceProfil { ProfilNotes profil(Long etudiantId); }` (404/503 relayés comme `NotesClient` existant).
  - `Cv @XmlRootElement(name="cv") { EtudiantInfo etudiant; Formation formation; double moyenne; String mention; List<CompetenceCv> competences (@XmlElementWrapper "competences", "competence"); List<LangueCv> langues; List<CertificatCv> certificats; String dateEdition; }`, `CompetenceCv { @XmlAttribute code; @XmlAttribute transversale; nom; Double pourcentage (absent si non évaluée); boolean evaluee }`, `LangueCv { @XmlAttribute niveau; langue }`, `CertificatCv { @XmlAttribute code; nom; organisme; Integer annee }`.
  - `cv.xsd` : niveau = énumération CECRL ; pourcentage décimal 0..100 `fractionDigits 1` ; code compétence `[A-Z]{1,4}` ; `xs:unique` sur `competence/@code` ; matricule 8 chiffres (même type que `releve.xsd`).
  - `CvMetier(SourceResultats, SourceProfil)` : `Cv construire(Long id)`, `String cvXml(Long id)`, `XPathReponse xpath(Long id, String expr)` ; `REQUETES_CV` (≥ 4) : compétences ≥ 80 %, niveau d'anglais, nombre de certificats, meilleure compétence, compétences non évaluées.
  - Routes : `GET /api/cv/{id}` (`application/xml`), `GET /api/cv/{id}/xpath?expr=`, `GET /api/cv/requetes`.
- [ ] **Step 1 : tests** — `CvXmlTest` : `exemple_conforme` (`cv_test.xml` valide) ; `niveauInvalide_rejete` (D1) ; `pourcentageHorsBornes_rejete` (120) ; `competenceEnDouble_rejetee` ; `requetesPredefinies_surExemple` (« compétences ≥ 80 % » → valeurs attendues du fichier de test ; « niveau d'anglais » → B2). `CvMetierTest` (fausses sources) : `construire_copieProfilEtResultat` ; `competenceNonEvaluee_sansPourcentage` ; `etudiantInconnu_404Relaye`.
- [ ] **Step 2 :** `$S/verify.sh /home/claude/NotaFSS/service-releves` → Expected : COMPILATION TESTS: ECHEC.
- [ ] **Step 3 :** implémenter (même patron que `ReleveMetier`/`XmlReleve`/`ReleveResource`) ; écrire `xml/cv_exemple.xml` (Essafi, données du jeu de test) et ajouter à `XmlDemo` : validation de `cv_exemple.xml`, rejet d'un CV en niveau `D1`, 3 requêtes XPath du CV ; documenter ces requêtes dans `requetes_xpath.md`.
- [ ] **Step 4 :** `$S/verify.sh /home/claude/NotaFSS/service-releves` → Expected : `Tests: 21 passés, 0 échoués` ; `cd xml && java XmlDemo.java | tail -1` → `TOUT EST CONFORME`.
- [ ] **Step 5 :** commit `feat(releves): CV XML validé par XSD et interrogeable en XPath`.

### Task 8 : IHM web — direction B et écrans Employabilité

**Files :**
- Modify : `service-notes/src/main/webapp/{index.html, css/style.css, js/api.js, js/app.js}`
- Modify : `$S/mock/mock.py` (nouvelles routes, données du jeu de test, scores issus de la logique de la Task 2 recopiée dans le faux back-end et marquée « données de test »), `$S/mock/shots.js`
- Create : `docs/img/ihm2_{accueil, competences, offres, offre_form, classement, detail_score, mon_espace, cv_xml, erreur_503}.png`

**Interfaces :**
- Consumes : routes REST de la Task 6 et `/notafss-releves/api/cv/...` de la Task 7.
- Produces : barre latérale navy en deux groupes « Scolarité » (6 vues existantes, comportement inchangé) et « Employabilité » (Compétences, Offres, Classement, Mon espace) ; sélecteur « Vue entreprise / Vue étudiant » en haut (vue étudiant = Mon espace + Compétences de l'étudiant choisi) ; `API.competences()`, `API.profil(id)`, `API.ajouterLangue(id, r)`, `API.supprimerLangue(id, l)`, `API.ajouterCertificat(id, r)`, `API.supprimerCertificat(id, c)`, `API.certificats()`, `API.offres()`, `API.offre(id)`, `API.creerOffre(r)`, `API.modifierOffre(id, r)`, `API.supprimerOffre(id)`, `API.classement(id)`, `API.offresEtudiant(id)`, `API.cv(id)`.
- Écrans (spec §8) : Compétences (barres colorées, « non évaluée », pastilles langues/certificats, ajout/suppression) ; Offres (cartes + formulaire avec total des poids en direct, bouton désactivé tant que ≠ 100 %) ; Classement (tableau rang/étudiant/score+barre/décision en pastille/indicateur incomplet, clic → panneau de détail du score avec critères transversaux barrés pour un stage, bonus, flux IHM → REST → SOAP) ; Mon espace (profil + offres triées, motif d'élimination, bouton « Voir mon CV XML »). États : chargement, vide, 503, erreurs de validation.

- [ ] **Step 1 : test (RED)** — étendre `shots.js` : ouvre chaque nouvel écran sur le faux back-end, vérifie (a) le bouton d'enregistrement d'une offre désactivé avec des poids à 90 % puis actif à 100 %, (b) l'ordre RETENU, RETENU, LISTE_ATTENTE, LISTE_ATTENTE, ELIMINE dans le classement de `OFF-2027-014`, (c) le message « Service Calcul indisponible » quand le faux back-end renvoie 503, (d) pas de défilement horizontal du `body` à 1366 px, puis enregistre les captures.
- [ ] **Step 2 :** `cd $S/mock && node shots.js $S/mock` → Expected : échecs (écrans absents).
- [ ] **Step 3 :** implémenter le style B (tokens CSS dans `:root`) et les écrans ; garder les identifiants et comportements des 6 vues existantes.
- [ ] **Step 4 :** même commande → Expected : les 4 contrôles OK et 9 captures ; relire visuellement 3 captures (classement, offre_form, mon_espace) ; copier les captures dans `docs/img/`.
- [ ] **Step 5 :** commit `feat(ihm): direction Campus clair et écrans employabilité`.

### Task 9 : Tests Postman/SoapUI, README

**Files :**
- Modify : `tests/NotaFSS.postman_collection.json` (dossier « Employabilité » : profil, langue 201 puis 409, certificat, offre 201, offre poids 90 → 422, référence en double → 409, classement 200, offres d'un étudiant, CV XML, XPath CV), `tests/soapui/README.md` + `tests/soapui/calculerScore_{ok,fault}.xml`, `README.md` (fonctionnalité, routes, ordre de lancement avec régénération `client-calcul`, répartition mise à jour, dépannage 422 « critères »)

**Interfaces :**
- Consumes : routes des Tasks 6–7 et contrat SOAP de la Task 2.

- [ ] **Step 1 :** ajouter au contrôle JSON existant le comptage attendu : `python3 -c "…"` doit afficher ≥ 42 requêtes et chaque nouvelle requête doit avoir un test de code HTTP → Expected avant modification : FAIL.
- [ ] **Step 2 :** écrire les requêtes, fichiers SoapUI et README.
- [ ] **Step 3 :** relancer → Expected : `≥ 42 requêtes Postman valides` ; `bash tests/verifier_deploiement.sh` → OK.
- [ ] **Step 4 :** commit `docs: tests et README employabilité`.

### Task 10 : Présentation et script vidéo

**Files :**
- Modify : `presentation/src/build_deck.js`, `presentation/NotaFSS_Presentation.pptx`, `docs/script_video.md`

**Interfaces :**
- Consumes : captures `docs/img/ihm2_*.png` (Task 8), contrat SOAP (Task 2), routes (Task 6), CV XML (Task 7).

- [ ] **Step 1 :** charger le skill `pptx-deck:create-deck` ; refaire le deck (≤ 22 slides) au thème B : titres sur navy, contenu clair, couleurs des services ; récit « des notes aux compétences, des compétences à l'embauche » ; slides de la spec §9 (problème élargi, architecture à jour, modèle de données, règles de score en 5 étapes, extrait WSDL `calculerScore`, routes REST, CV XML + XSD + XPath, captures IHM, démo, bilan et répartition) ; sommaire cliquable et liens de démo conservés ; notes orales `[Yassine]`/`[Ahmed]` sur chaque slide, répartition équilibrée.
- [ ] **Step 2 :** `python3 <qa_deck.py> presentation/NotaFSS_Presentation.pptx | tail -1` → Expected : aucun défaut ; contrôle python : chaque slide a une note contenant `[`, nombre de slides ≤ 22, temps de parole de chaque orateur entre 40 % et 60 % (nombre de mots des notes).
- [ ] **Step 3 :** rendre 4 slides en PNG et les relire (titre, règles de score, captures, architecture).
- [ ] **Step 4 :** mettre à jour `docs/script_video.md` (≈ 8 min : ajout démo compétences → offre → classement → détail du score → CV XML, et SoapUI `calculerScore` en faute) ; commit `docs: présentation et script vidéo employabilité`.
