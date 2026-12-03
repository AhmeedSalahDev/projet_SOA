# NotaFSS — Conception du mini-projet SOA (binôme)

## 1. Intention

Mini-projet du module *Architecture SOA et services web* (LSI3, FSS, 2026-2027), réalisé en **binôme**.
But : obtenir la meilleure note sur la grille officielle (10 critères × 2 pts) en appliquant **fidèlement les notions et le code des cours** (Jakarta XML Web Services, client SOAP wsimport, JAXB, REST/JAX-RS, JPA/CRUD, XML/XSD/XPath) sur un sujet original : **NotaFSS**, plateforme de gestion des notes de la faculté.

On part du code existant `NotaFSS.zip` (3 services qui fonctionnent) et on l'améliore pour couvrir chaque critère.

Dépôt final attendu (par l'utilisateur) : **1. présentation**, **2. lien GitHub**, **3. capsule vidéo**.

### État actuel du code fourni (`NotaFSS.zip`, analysé)
- `service-calcul` : SOAP `CalculService` (`calculerMoyenne(double[] notes, double[] coefficients)`), pas d'interface séparée, pas de JAXB explicite, erreurs = `IllegalArgumentException` (Fault générique), `Endpoint.publish` sur :8081.
- `service-notes` : REST sur **Grizzly** (pas Tomcat), JPA directement dans les ressources (pas de couche métier/DAO), CRUD étudiants/matières/notes, appel SOAP par **XML écrit à la main** (`HttpClient`).
- `service-releves` : `com.sun.net.httpserver` sur :8082, **lit MySQL en JDBC** (couplage), génère le XML en DOM, XSD simple, XPath.
- `donnees_test.sql` : inserts seulement (tables créées par Hibernate), pas de contraintes.
- Pas d'IHM, pas de fichiers XML livrables, pas de tests Postman/SoapUI.
→ Le travail est une **refonte guidée** : on garde le domaine, les règles de calcul et l'idée des 3 services, on reconstruit chaque module selon les cours.

### Sources de cours utilisées (fournies)
TP1 (XML/XSD/XPath), TP2 + cours « Mise en œuvre d'un premier SOA » (Jakarta XML WS), cours « Web Service SOAP » (cycle de vie, proxy/skeleton, RMI/CORBA, UDDI), semaine 5 (client wsimport), semaine 6 (JAXB : model/metier/service/serveur), cours REST partie 1 (principes, bonnes pratiques, Jersey/Tomcat, `@ApplicationPath`), cours « Intégration MySQL » et « CRUD complet » (persistence.xml, DAO, POST/GET/PUT/DELETE ↔ save/find/merge/remove), TP3, énoncé du mini-projet et grille d'évaluation.

## 2. Objectifs / non-objectifs / anti-objectifs

**Objectifs**
- Couvrir explicitement chaque critère de la grille (tableau §8) avec une preuve visible (code, test, slide).
- Respecter la structure en couches du cours : `model`, `metier`, `service`, `serveur` (+ `dao` pour JPA).
- Travail réparti **à parts égales** entre les deux étudiants (§9).
- Présentation **interactive** (sommaire cliquable, navigation entre parties), design assorti au thème, **notes orales** indiquant qui parle et quoi dire, schémas inspirés du cours, captures de code.
- Script de la capsule vidéo (qui dit quoi, timing, démo).

**Non-objectifs**
- Authentification / rôles (enseignant vs étudiant) : hors périmètre, mentionné comme évolution.
- Annuaire UDDI réel : on explique son rôle, l'URL `?wsdl` sert d'annuaire.
- Déploiement cloud, Docker.

**Anti-objectifs (échec même si « ça marche »)**
- Un client SOAP qui écrit le XML à la main (le cours exige un **proxy généré** depuis le WSDL).
- Des services qui partagent la même base (le service Relevés ne doit **pas** lire MySQL directement).
- Une démo qui ne se lance pas chez le binôme : chaque étape doit être reproductible depuis le README.
- Du code non expliqué dans la présentation ou la vidéo.

## 3. Contraintes

- Environnement du binôme : Windows, IntelliJ, **JDK 21 ou 26** (déjà installé : 26 ; recommander 21 pour Hibernate), **Tomcat 11.0.21** (déjà installé), XAMPP (MySQL/MariaDB, root sans mot de passe), Postman, SoapUI.
- Versions du cours à privilégier : jakarta.xml.ws-api 4.0.0/4.0.x, jaxws-rt 4.0.2, jakarta.jws-api 3.0.0, jakarta.xml.bind-api 4.0.0, jaxb-runtime 4.0.2, Jersey 3.1.x (`jersey-container-servlet`, `jersey-media-json-binding`), JPA 3.1 + Hibernate 6.4.4, mysql-connector-j 8.3.0.
- Le code ne peut pas être exécuté dans l'environnement de l'assistant (pas d'accès à Maven Central) : il est vérifié par compilation contre les API Jakarta (sources GitHub) et par des tests JDK purs (métier, XML/XSD/XPath) ; l'exécution complète est faite par le binôme.
- Dépôt GitHub sans `target/`, avec README (installation + lancement) et script SQL (création + jeu de test). **Le dépôt est créé et poussé en dernier**, après validation de tout le reste par le binôme.

## 4. Approches considérées

| Approche | Description | Compromis |
|---|---|---|
| **A. 3 services autonomes** ✅ *choisie* | Calcul (SOAP, `Endpoint.publish` :8081) · Notes (REST + MySQL, war Tomcat, héberge l'IHM web) · Relevés (REST war Tomcat, XML/JAXB/XSD/XPath, obtient ses données du service Notes en REST) | + meilleure justification SOA (une responsabilité par service, couplage faible, interopérabilité) ; − un programme Java + deux wars à lancer |
| B. 2 services | Calcul SOAP + Notes REST ; relevé XML intégré à Notes | + plus simple ; − partie XML diluée, découpage moins justifiable |
| C. Monolithe | Tout dans un seul war | + trivial à lancer ; − n'est plus une architecture orientée services |

Interface graphique : **web** (HTML/CSS/JS servi par le war Notes) — choisie par le binôme. JavaFX écarté (configuration plus lourde, moins visuel pour la vidéo).

## 5. Architecture retenue

```
Navigateur (IHM web : index.html + app.js)
   │ HTTP/JSON (fetch)                         │ HTTP (XML)
   ▼                                           ▼
[Service Notes]  war « notafss-notes »     [Service Relevés]  war « notafss-releves »
 Tomcat :8080 /notafss-notes/api/...        Tomcat :8080 /notafss-releves/api/...
 JAX-RS/Jersey + JPA/Hibernate              JAX-RS/Jersey + JAXB + JAXP (XSD, XPath)
   │ JPA                │ SOAP (proxy wsimport)        │ REST client (JSON)
   ▼                    ▼                              └──► Service Notes
 MySQL notafss     [Service Calcul]  Endpoint.publish http://localhost:8081/NotaFSS/CalculService
                    JAX-WS + JAXB, WSDL/XSD générés
```

Même hôte/port (Tomcat 8080) pour les deux wars → l'IHM peut appeler les deux sans CORS.

## 6. Description des modules (dépôt `NotaFSS/`)

```
NotaFSS/
├── README.md                 installation, ordre de lancement, tests
├── database/notafss.sql      CREATE DATABASE + tables + contraintes + jeu de test
├── xml/                      livrables XML : plan_etudes.xml/.xsd, releve_exemple.xml/releve.xsd, requetes_xpath.md, XmlDemo (JAXP)
├── service-calcul/           SOAP (Jakarta XML WS + JAXB)
├── client-calcul/            proxy SOAP généré par wsimport (+ ClientConsole)
├── service-notes/            REST + JPA/MySQL + IHM web (war)
├── service-releves/          REST + JAXB + XSD + XPath (war)
├── tests/                    collection Postman, projet/requêtes SoapUI
└── docs/                     conception, schémas
```

### 6.1 Service Calcul (SOAP) — responsabilité : calcul officiel des résultats
Couches du cours :
- `model` : `LigneNote` (matière, coefficient, note) et `ResultatMoyenne` (moyenne, mention, décision, totalCoefficients, nombreMatieres) annotés **JAXB** (`@XmlRootElement`, `@XmlType(propOrder)`, `@XmlElement`, `@XmlAccessorType`).
- `metier` : `ICalculMoyenne` / `CalculMoyenne` (moyenne pondérée arrondie à 2 décimales, mention, décision) — réutilisable hors SOAP.
- `service` : `ICalculWS` (`@WebService(name, targetNamespace)`, `@WebMethod(operationName)`, `@WebParam`, `@WebResult`) et `CalculWS` (`@WebService(endpointInterface, serviceName, portName)`) qui **délègue** au métier.
- `exception` : `NotesInvalidesException` annotée `@WebFault` → **SOAP Fault** (liste vide, note hors [0,20], coefficient ≤ 0).
- `serveur` : `ServeurJWS` → `Endpoint.publish("http://localhost:8081/NotaFSS/CalculService", new CalculWS())`.
Opérations : `calculerMoyenne(List<LigneNote> lignes) : ResultatMoyenne` et `determinerMention(double moyenne) : String`.
Règles (*choix de l'assistant*, simplifiées, système LMD) : une seule session (principale), moyenne annuelle pondérée par coefficients avec **compensation** entre matières ; décision **Admis** si moyenne ≥ 10, sinon **Rattrapage** ; mentions Passable [10,12[, Assez bien [12,14[, Bien [14,16[, Très bien ≥ 16, « Ajourné » si < 10. Sessions de rattrapage, semestres et notes éliminatoires = évolutions citées, non implémentées.
Contrat : `?wsdl` et `?xsd=1` consultés et commentés (portType, binding document/literal, service, port).

### 6.2 Client Calcul (proxy) — cycle de vie : consommation
- Module Maven `client-calcul` avec `jaxws-maven-plugin` (wsimport) sur l'URL du WSDL vivant → classes générées (`CalculService`, `ICalculWS`, `LigneNote`, `ResultatMoyenne`, `NotesInvalidesException_Exception`, `ObjectFactory`…).
- `ClientConsole` : démonstration du proxy (cas normal + SOAP Fault).
- `mvn install` → jar réutilisé par le service Notes (proxy = stub côté client, cf. cours).

### 6.3 Service Notes (REST + BD + IHM)
Couches : `model` (entités JPA `Etudiant`, `Matiere`, `Note`), `dao` (`EtudiantDAO`, `MatiereDAO`, `NoteDAO` avec EntityManager, transactions, `finally close`), `metier` (règles et validations, appel du service Calcul via le proxy), `service` (ressources JAX-RS), `serveur.rest` (`RestApplication @ApplicationPath("/api")`), `dto` (vues JSON des notes et du résultat), `exception` + `ExceptionMapper` (JSON d'erreur uniforme).

Ressources RESTful (noms au pluriel, verbes HTTP, codes de statut, JSON) :

| Verbe | URI | Effet | Codes |
|---|---|---|---|
| GET | /api/etudiants | liste (option `?q=` recherche nom) | 200 |
| GET | /api/etudiants/{id} | un étudiant | 200, 404 |
| POST | /api/etudiants | créer | 201 + Location, 400, 409 (email déjà utilisé) |
| PUT | /api/etudiants/{id} | modifier | 200, 400, 404, 409 |
| DELETE | /api/etudiants/{id} | supprimer (+ ses notes) | 204, 404 |
| idem | /api/matieres… | CRUD matières (code unique, coefficient 1–5) | 200/201/204, 400, 404, 409 |
| GET | /api/notes?etudiantId= | notes (filtre) | 200 |
| POST/PUT/DELETE | /api/notes[/{id}] | CRUD notes (0 ≤ note ≤ 20 ; un seul couple étudiant/matière) | 201/200/204, 400, 404, 409 |
| GET | /api/etudiants/{id}/notes | sous-ressource : notes d'un étudiant | 200, 404 |
| GET | /api/etudiants/{id}/resultat | appelle **SOAP** via proxy → moyenne, mention, décision + détail | 200, 404, 422 (SOAP Fault), 503 (Calcul indisponible) |

Cohérence : validation dans `metier` (champs obligatoires, email, bornes), contraintes BD (UNIQUE, FK ON DELETE CASCADE, CHECK), 404 sur ressource absente, 409 sur conflit d'unicité.

IHM web (`src/main/webapp`) : onglets **Étudiants**, **Matières**, **Notes** (tableaux + formulaires CRUD), **Résultats** (choix d'un étudiant → carte moyenne/mention/décision, venant du SOAP), **Relevé XML** (affiche le XML produit par le service Relevés + zone XPath avec requêtes prêtes). Messages d'erreur clairs (bandeau avec code HTTP et message), états vides, confirmation avant suppression.

### 6.4 Service Relevés (XML) — responsabilité : document officiel interopérable
- Obtient `GET /notafss-notes/api/etudiants/{id}/resultat` via le **client JAX-RS** (REST → JSON), **sans accès à MySQL**.
- `model` JAXB : `Releve`, `EtudiantInfo`, `MatiereNote`, `Resultat` → **marshalling** JAXB en XML, validé par `releve.xsd` (Marshaller.setSchema / Validator JAXP).
- Ressources : `GET /api/releves/{id}` (application/xml), `GET /api/releves/{id}/xpath?expr=` (résultats JSON), `GET /api/releves/{id}/requetes` (requêtes XPath prédéfinies et leurs résultats).
- Erreurs : 400 (XPath invalide), 404 (étudiant absent), 502/503 (service Notes indisponible).

### 6.5 Livrables XML (`xml/`)
- `plan_etudes.xml` + `plan_etudes.xsd` : formation LSI3, semestres, matières (code `[A-Z]{3}[0-9]{3}`, coefficient 1–5, crédits), enseignants ; `xs:key`/`xs:keyref`, énumérations, restrictions.
- `releve_exemple.xml` + `releve.xsd` : relevé d'un étudiant (types `noteType` 0–20 à 2 décimales, `mentionType`, `decisionType`, `xs:date`, pattern email/matricule).
- `requetes_xpath.md` : 8–10 requêtes commentées (sélection, prédicats, fonctions `count`, `sum`, jointure par clé).
- `XmlDemo.java` : validation + exécution des requêtes (JAXP), sortie console capturée.

## 7. Présentation et vidéo

- Deck PPTX (create-deck / PptxGenJS), ~16 slides, thème sombre « académique » cohérent avec le schéma NotaFSS (cyan XML, violet SOAP, vert REST, or pour les acteurs).
- Interactivité : sommaire cliquable, pastilles de navigation par partie, bouton retour sommaire.
- Contenu : sujet et valeur ajoutée (B5) · architecture (A2) · XML/XSD/XPath (A1) · cycle de vie SOAP en 7 étapes avec proxy/skeleton (A3) · REST + BD + CRUD (B1, B2) · IHM (B3) · SW et applications réparties : RMI/CORBA ↔ SOAP ↔ REST (IDL ↔ WSDL, stub ↔ proxy, skeleton) (B6) · répartition du binôme · démo · bilan.
- Notes orales par slide, préfixées par l'orateur ([Yassine] / [Ahmed]), avec durée indicative.
- Script de la capsule vidéo (B4) : plan minuté, qui parle, quoi montrer à l'écran.
- Durées (*choix de l'assistant*, l'énoncé dit « durée à confirmer ») : présentation ≈ 12 min (6 min par étudiant), vidéo ≈ 7 min dont ≈ 3 min de démo. Facile à raccourcir si le prof fixe une autre durée.

## 8. Couverture de la grille

| Critère | Preuve |
|---|---|
| A1 XML, XSD, XPath | `xml/` (2 XML, 2 XSD riches, requêtes), relevé généré validé, endpoint XPath, onglet IHM |
| A2 Notions du cours | 3 services justifiés, couches model/metier/service/serveur/dao, interopérabilité JSON/XML/SOAP |
| A3 SOAP + JAXB | annotations, publication, WSDL/XSD, proxy wsimport, SoapUI, SOAP Fault, objets JAXB |
| B1 REST + BD | Jersey + JPA/MySQL, URI ressources, verbes, codes, JSON |
| B2 CRUD | 3 entités en CRUD complet, validation, 404/409, contraintes BD |
| B3 IHM | interface web consommant les services, erreurs affichées |
| B4 Vidéo | script fourni (enregistrement par le binôme) |
| B5 Sujet | cas réel de la fac, valeur ajoutée (calcul officiel unique, relevé interopérable) |
| B6 SW ↔ applis réparties | slide + vidéo : RMI/CORBA vs SW, contrat, proxy/skeleton, ressource REST |
| Pairs | (fiches de feedback : hors code, rappel dans le README) |

## 9. Répartition du binôme (équilibrée)

| Étudiant 1 — **Mohamed Yassine Essafi** — « SOAP & XML » | Étudiant 2 — **Ahmed Salah** — « REST, BD & IHM » |
|---|---|
| Service Calcul (SOAP, JAXB, Fault) | Service Notes (REST, JPA, DAO, CRUD) |
| Client proxy wsimport + tests SoapUI | Script SQL + tests Postman |
| Service Relevés (JAXB, XSD, XPath) + livrables `xml/` | IHM web |
| Slides : A1, A3, B6 (middlewares) | Slides : A2 architecture, B1, B2, B3 |
| Vidéo : architecture + SOAP/XML | Vidéo : REST/BD + démo IHM |
Commun : sujet (B5), intégration, README, conclusion, feedback aux pairs.

## 10. Laissé au constructeur

Noms exacts des classes internes, style CSS de l'IHM, jeu de données de test (≥ 4 étudiants, 6 matières, notes variées dont un cas « Rattrapage »), ports exacts si conflit, contenu des captures (rendu HTML de code ; captures d'exécution réelles à refaire par le binôme).
