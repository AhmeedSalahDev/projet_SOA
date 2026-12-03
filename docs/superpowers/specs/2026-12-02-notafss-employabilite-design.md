# NotaFSS Employabilité : conception de l'extension

**Date :** 2026-12-02 · **Binôme :** Mohamed Yassine Essafi (SOAP & XML), Ahmed Salah (REST, BD & IHM)
**Base :** branche `refonte-notafss` (3 services : Notes REST, Calcul SOAP, Relevés XML) et conception `2026-11-29-notafss-design.md`.

## 1. Intention et pourquoi

Avant la soutenance, l'enseignante a jugé NotaFSS « un peu simple et limité ». Elle propose d'aller au-delà de la gestion des notes vers l'**employabilité**. À partir des notes, on construit un **profil de compétences** en pourcentage (Java, C, XML…). On y ajoute les **compétences utiles à l'embauche** (certificats, langues). Ces éléments servent à **classer les étudiants pour une offre de stage ou d'emploi**. Pour un stage, par exemple, les matières transversales ne comptent pas.

Il y a deux publics :
- **l'entreprise ou la faculté** définit une offre avec ses critères (% par compétence, niveau de langue requis, certificats valorisés) et obtient un classement des étudiants ;
- **l'étudiant** consulte son profil de compétences et les offres qui lui correspondent.

Le binôme veut surtout **une présentation nettement plus forte** et **une interface graphique professionnelle et moderne** dont les couleurs correspondent au thème.

## 2. Objectifs, non-objectifs, anti-objectifs

**Objectifs**
- Profil de compétences calculé automatiquement à partir des notes, à travers une correspondance matière → compétence.
- Langues (CECRL A1–C2) et certificats rattachés aux étudiants.
- Offres (STAGE ou EMPLOI) avec critères pondérés, seuil de langue et bonus de certificats.
- Classement des candidats pour une offre et liste des offres compatibles pour un étudiant.
- Score officiel calculé par le **service SOAP** (nouvelle opération dans le WSDL).
- **CV XML** produit par le service Relevés, validé par un XSD et interrogeable en XPath.
- IHM web refaite dans la direction **B · Campus clair**, choisie sur les maquettes.
- Présentation et script vidéo mis à jour autour de cette nouvelle valeur ajoutée.

**Non-objectifs**
- Authentification et rôles réels (connexion entreprise / étudiant). Un sélecteur « vue entreprise / vue étudiant » dans l'IHM suffit.
- Candidature en ligne, messagerie, upload de CV PDF.
- Un 4ᵉ service (option 2 écartée).

**Anti-objectifs** (ce qui ferait échouer même si « ça marche »)
- Un score calculé à deux endroits avec deux résultats différents : seul le SOAP calcule.
- Une démo qui casse le CRUD, le résultat ou le relevé déjà en place : tout l'existant doit rester vert.
- Une IHM « jolie » mais illisible au vidéoprojecteur, ou qui perd les couleurs des 3 services.

## 3. Contraintes

- Mêmes technologies et versions que le projet actuel : Jakarta XML WS 4.0.2 / JAXB 4, Jersey 3.1.11 + JSON-B, Hibernate 6.4.4, MySQL (XAMPP, MariaDB compatible), Tomcat 10.1/11, JDK 17+.
- Les couches du cours sont conservées : `model` → `metier` → `service` → `serveur` (+ `dao`).
- Le service Relevés n'accède toujours pas à la base : il passe par l'API Notes.
- Dans cet environnement de travail, Maven Central est inaccessible. On compile et on teste avec les sources d'API et le runner JUnit déjà utilisés. Les étudiants valideront l'exécution réelle (Tomcat, MySQL, SOAP) chez eux.
- Le client SOAP est généré par wsimport. Après l'ajout de `calculerScore`, il faut régénérer `client-calcul` (le README le dira).

## 4. Approches envisagées

| | Approche | Gain | Coût |
|---|---|---|---|
| **1 (choisie)** | Étendre les 3 services : Notes (données + classement), Calcul (score SOAP), Relevés (CV XML) | La nouveauté apparaît dans les 3 technologies du cours. Architecture inchangée, démo robuste | Pas de service supplémentaire sur le schéma |
| 2 | 4ᵉ service REST « Employabilité » | Schéma plus riche | Un `.war` de plus, plus de code, démo plus fragile |
| 3 | Tout dans Notes, score en Java local | Le plus rapide | Le SOAP ne sert plus pour la nouveauté. Écartée |

Le binôme a choisi l'approche **1**.

## 5. Modèle de données (ajouts à `database/notafss.sql`)

```
competences(id, code CHAR(4) UNIQUE, nom, transversale BOOLEAN)
matieres  + competence_id BIGINT NULL FK → competences   (une matière → une compétence)
langues_etudiant(id, etudiant_id FK CASCADE, langue VARCHAR(30), niveau ENUM('A1','A2','B1','B2','C1','C2'),
                 UNIQUE(etudiant_id, langue))
certificats(id, code VARCHAR(12) UNIQUE, nom, organisme)
certificats_etudiant(etudiant_id FK CASCADE, certificat_id FK CASCADE, annee SMALLINT, PK(etudiant_id, certificat_id))
offres(id, reference CHAR(12) UNIQUE ex. 'OFF-2027-014', titre, entreprise, type ENUM('STAGE','EMPLOI'),
       places INT CHECK ≥1, langue VARCHAR(30) NULL, niveau_min ENUM(...) NULL)
criteres(offre_id FK CASCADE, competence_id FK, poids INT CHECK 1..100, PK(offre_id, competence_id))
offre_certificats(offre_id FK CASCADE, certificat_id FK, bonus DOUBLE CHECK 0..10, PK(offre_id, certificat_id))
```

**Jeu de test**
- Compétences : JAVA (JEE302), XML (SOA301), BD (BDA303), RES (RES304), GL (GLO306), C (**nouvelle matière PRG201 « Programmation C », coef. 2**), ANG (ANG305, **transversale**).
- PRG201 reçoit des notes pour les 5 étudiants. Gharbi garde son trou en GLO306 pour le cas « notes incomplètes ».
- Langues et certificats (ex. Oracle Java SE, CCNA, TOEIC) répartis de façon à produire les situations de démo : un retenu, une liste d'attente, un éliminé sur la langue (Karray en Anglais A2), un dossier incomplet.
- 3 offres :
  - **OFF-2027-014** : stage Java/XML, NovaSoft Sfax (entreprise fictive), 2 places, Anglais ≥ B1. Critères Java 35, XML 30, BD 15, GL 10, Anglais 10 (total 100). Pour ce stage, l'Anglais (transversal) est retiré et les 90 restants sont ramenés à 100, ce qui montre la règle stage en démo. Bonus Oracle Java +5.
  - **Emploi « Développeur back-end »** : avec Anglais et bonus de certificats.
  - **Stage « Réseaux »** : orienté RES et C.

## 6. Règles de calcul

**Profil de compétences** (service Notes, `CompetenceMetier`)
- Pourcentage d'une compétence = moyenne pondérée par les coefficients des notes des matières qui lui sont rattachées, × 5. Une note sur 20 devient un pourcentage, arrondi à 1 décimale.
- Une compétence sans aucune note pour l'étudiant est « non évaluée » (`pourcentage = null`). Elle n'est pas comptée comme 0 dans le profil.

**Score pour une offre** (service Calcul, SOAP `calculerScore`), dans cet ordre :
1. **Validation** : la somme des poids fait 100, chaque poids est dans 1..100 et chaque pourcentage dans 0..100 (ou absent). Sinon : `SOAP Fault` `CriteresInvalidesException`, relayée par REST en 422.
2. **Seuil de langue** : si l'offre exige un niveau et que l'étudiant ne l'a pas (niveau absent ou inférieur dans l'ordre A1 < … < C2), la décision est `ELIMINE`, le motif est « Langue < B1 » et le score vaut 0.
3. **Règle de type** : pour un **STAGE**, les critères portant sur une compétence **transversale** sont retirés et les poids restants sont ramenés à 100 (règle proportionnelle). Pour un **EMPLOI**, tous les critères comptent.
4. **Base** = Σ(poids × pourcentage) / Σ(poids). Une compétence non évaluée compte pour 0 et lève l'indicateur `incomplet = true`.
5. **Bonus** = somme des bonus des certificats valorisés que l'étudiant possède. Il s'applique aux deux types. **Score = min(100, base + bonus)**, arrondi à 1 décimale.
- La réponse contient : `score`, `base`, `bonus`, `incomplet`, `elimine`, `motif`, et le détail par critère (poids effectif, pourcentage, contribution). C'est ce détail qui permet à l'IHM d'expliquer le score.

**Classement** (service Notes, `ClassementMetier`)
- Un appel `calculerScore` par étudiant, puis un tri par score décroissant. En cas d'égalité, la moyenne générale départage, puis le matricule.
- Décision, dans l'ordre des rangs :
  - `ELIMINE` si le seuil de langue n'est pas atteint ;
  - `RETENU` pour les `places` premiers non éliminés avec score ≥ 50 ;
  - `LISTE_ATTENTE` pour les autres ≥ 50 ;
  - `NON_RETENU` sous 50.
- `incomplet` reste un indicateur affiché à côté de la décision. Il ne modifie pas la décision.
- Le seuil de 50 est une constante nommée.

## 7. Contrats des services

**Calcul (SOAP)** : ajouts à `ICalculWS`, mêmes namespace et port.
```
ResultatScore calculerScore(@WebParam(name="demande") DemandeScore demande) throws CriteresInvalidesException
DemandeScore  { typeOffre (STAGE|EMPLOI), niveauRequis?, niveauEtudiant?, List<CritereScore> criteres, List<Double> bonusObtenus }
CritereScore  { competence, poids, pourcentage?, transversale }
ResultatScore { score, base, bonus, incomplet, elimine, motif?, List<DetailCritere> details }
```
Les classes JAXB vont dans `model`, la logique dans `metier/CalculScore`, et la `@WebFault` est la nouvelle exception. Les opérations existantes restent inchangées.

**Notes (REST, JSON)** : nouvelles ressources.

| Verbe | URI | Rôle | Codes |
|---|---|---|---|
| GET | `/api/competences` | liste des compétences et matières rattachées | 200 |
| GET | `/api/etudiants/{id}/competences` | profil : compétences en %, langues, certificats | 200, 404 |
| GET/POST/DELETE | `/api/etudiants/{id}/langues[/{langue}]` | langues de l'étudiant | 200/201/204, 400, 404, 409 |
| GET/POST/DELETE | `/api/etudiants/{id}/certificats[/{certId}]` | certificats de l'étudiant | 200/201/204, 404, 409 |
| GET | `/api/certificats` | référentiel des certificats | 200 |
| GET/POST/PUT/DELETE | `/api/offres[/{id}]` | CRUD offres, critères et bonus inclus | 200/201/204, 400, 404, 409, 422 (poids ≠ 100) |
| GET | `/api/offres/{id}/classement` | classement via SOAP | 200, 404, 422, 503 |
| GET | `/api/etudiants/{id}/offres` | toutes les offres avec le score de l'étudiant, triées par score (éliminées en fin de liste avec leur motif) ; pas de rang ni de décision | 200, 404, 503 |

L'appel SOAP passe par la même façade `CalculGateway`, étendue de `calculerScore`. Cela permet de la remplacer par un faux dans les tests. Les erreurs gardent le format JSON existant.

**Relevés (REST, XML)**
- `GET /api/cv/{id}` renvoie un CV XML (`xml/cv.xsd`) : identité, formation (moyenne, mention), compétences avec %, langues, certificats. Il est validé par le schéma avant envoi.
- `GET /api/cv/{id}/xpath?expr=` et des requêtes XPath prédéfinies, par exemple « compétences ≥ 80 % », « niveau d'anglais » ou « nombre de certificats ».
- Un exemple `xml/cv_exemple.xml` est ajouté, et `XmlDemo` le vérifie aussi.

## 8. Interface graphique (direction B · Campus clair)

Maquette de référence : https://claude.ai/artifact/5JjYbc1kHZ6CuNN3oo9rvU, section B.

**Identité visuelle**
- Barre latérale navy `#0f1830`, contenu sur fond `#f3f6fb`, cartes blanches avec ombre légère.
- Action principale en vert REST (`#0f9f6e` sur fond clair).
- Or `#f59e0b` pour les rangs et les distinctions. Violet SOAP et cyan XML servent de marqueurs du service concerné (badges, pastilles d'état).
- Polices : Space Grotesk pour les titres, Inter pour le texte, JetBrains Mono pour les matricules et les chiffres. Chiffres en `tabular-nums`.

**Toute l'IHM existante** (6 onglets) est restylée dans cette direction. Le comportement existant ne change pas.

**Navigation** en deux groupes : « Scolarité » (existant) et « Employabilité » (nouveau). Un sélecteur « Vue entreprise / Vue étudiant » se trouve en haut.

**Nouveaux écrans**
- **Compétences** : choix d'un étudiant. Barres par compétence colorées, avec la mention « non évaluée » si besoin. Pastilles langues et certificats. Ajout et suppression de langues et de certificats.
- **Offres** : liste des offres sous forme de cartes (type, places, entreprise). Formulaire de création et de modification avec un total des poids en direct, bloqué tant qu'il ne vaut pas 100 %. Seuil de langue et bonus de certificats.
- **Classement** : tableau rang / étudiant / score avec barre / décision en pastille / indicateur incomplet. Un clic sur une ligne ouvre le détail du score (contribution de chaque critère, critères transversaux barrés pour un stage, bonus). Un rappel du flux « IHM → REST → SOAP » montre l'architecture.
- **Mon espace (vue étudiant)** : profil de l'étudiant et offres compatibles triées par score, avec la raison d'une élimination éventuelle. Bouton « Voir mon CV XML ».

**États** : chargement, liste vide, service Calcul indisponible (503 affiché clairement), erreur de validation. Le tout reste lisible à 1366 px et au vidéoprojecteur.

## 9. Présentation, vidéo, documentation

**Le deck (PptxGenJS, `build_deck.js`) est refait autour du nouveau récit** : « des notes aux compétences, des compétences à l'embauche ».
- Le thème passe à l'identité B : titres sur navy, contenu sur clair.
- Slides ajoutées ou refaites :
  - problème élargi (employabilité) ;
  - architecture mise à jour ;
  - modèle de données ;
  - règles de score (schéma des 5 étapes) ;
  - contrat SOAP `calculerScore` (extrait WSDL) ;
  - nouvelles ressources REST ;
  - CV XML + XSD + XPath ;
  - captures de la nouvelle IHM ;
  - démo ;
  - bilan et répartition mise à jour.
- On garde l'interactivité (sommaire cliquable), les notes d'orateur [Yassine]/[Ahmed] et la répartition équitable.

**Autres livrables**
- Le script vidéo est mis à jour (≈ 8 min) avec la démo du classement.
- README : nouvelles routes, régénération du client wsimport, nouveau jeu de test.
- Postman : nouvelles requêtes. SoapUI : requêtes `calculerScore` normale et en faute.

**Répartition**
- Yassine : `calculerScore` SOAP, CV XML / XSD / XPath, client wsimport.
- Ahmed : tables SQL, ressources REST, classement, IHM.
- Le deck et la vidéo restent un travail commun.

## 10. Tests attendus

- Calcul (SOAP métier) :
  - pondération simple ;
  - règle stage (transversale retirée, poids renormalisés) ;
  - emploi (tout compte) ;
  - seuil de langue (absent, inférieur, égal) ;
  - bonus et plafond 100 ;
  - compétence non évaluée → `incomplet` ;
  - poids ≠ 100 → faute.
- Notes :
  - pourcentage d'une compétence (pondéré, arrondi, non évaluée) ;
  - classement (tri, départage, places, seuil 50, éliminés) avec une `CalculGateway` factice ;
  - validation des offres (poids = 100, places ≥ 1, niveau CECRL valide).
- Relevés : CV conforme au XSD, CV invalide rejeté, requêtes XPath du CV.
- `XmlDemo` : `cv_exemple.xml` conforme, plus des cas invalides.
- Tous les tests existants (37) restent verts.

## 11. Laissé au constructeur

- Les noms internes des classes, DTO et fichiers JS/CSS, en suivant les conventions existantes.
- Les valeurs exactes du jeu de test (langues, certificats, notes PRG201), tant qu'elles produisent les situations de démo listées en §5.
- La forme exacte du XSD du CV et la liste des requêtes XPath prédéfinies (au moins 4).
- Le découpage exact des slides, à condition de couvrir la liste en §9 et de rester ≤ 22 slides.

## 12. Choix faits par Claude (à vérifier par le binôme)

- PRG201 « Programmation C » est ajoutée pour que la compétence C vienne des notes.
- Une matière correspond à une seule compétence, et le caractère transversal est porté par la compétence.
- Une compétence non évaluée compte pour 0 dans le score, avec l'indicateur « incomplet ».
- Le bonus de certificats s'applique aux stages comme aux emplois, plafonné à 100.
- Pour un stage, les poids sont renormalisés proportionnellement après le retrait des critères transversaux.
- Le seuil de décision vaut 50, et le départage se fait par moyenne générale puis par matricule.
- Pas d'authentification : un simple sélecteur de vue.
- « Offres compatibles » (vue étudiant) : toutes les offres, avec le score de l'étudiant et un indicateur ≥ 50, sans rang ni décision. Cela fait un appel SOAP par offre et non le classement complet de chaque offre. Le rang reste visible côté entreprise.
- Poids de l'offre phare : Java 35, XML 30, BD 15, GL 10, Anglais 10. La maquette indiquait 40/30/20/10 sans Anglais. L'Anglais est gardé pour que la règle stage se voie.
