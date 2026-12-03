# NotaFSS – Gestion des notes en architecture orientée services

Mini-projet du module **Architecture SOA et services web**, LSI3, Faculté des Sciences de Sfax (2026-2027).
Binôme : **Mohamed Yassine Essafi** (SOAP & XML), **Ahmed Salah** (REST, base de données & IHM).

NotaFSS gère les notes des étudiants **et les transforme en employabilité**. Les enseignants saisissent les notes. Le système calcule la moyenne, la mention et la décision par un service officiel, et produit un relevé de notes en XML validé par un schéma.

À partir des notes, NotaFSS calcule un **profil de compétences** en % (Java, XML, C, bases de données…). Il y ajoute les **langues** (niveau CECRL A1 à C2) et les **certificats** de l'étudiant. Une entreprise ou la faculté publie une **offre de stage ou d'emploi** avec des critères pondérés (% par compétence), un niveau de langue exigé et des certificats valorisés. NotaFSS **classe alors les candidats**. Pour un stage, les matières transversales (Anglais) ne comptent pas. L'étudiant, lui, voit son profil, les offres qui lui correspondent et son **CV XML**.

## Architecture : 3 services indépendants

```
 Navigateur (IHM web)
   │  REST / JSON                          │  REST (XML)
   ▼                                       ▼
 ┌────────────────────────────┐   ┌──────────────────────────────┐
 │ Service Notes  (REST)      │◄──│ Service Relevés  (REST)      │
 │ JAX-RS/Jersey + JPA/MySQL  │   │ JAXB → XML, XSD, XPath       │
 │ war : /notafss-notes       │   │ war : /notafss-releves       │
 └──────┬──────────────┬──────┘   └──────────────────────────────┘
        │ JPA          │ SOAP (proxy généré par wsimport)
        ▼              ▼
     MySQL      ┌────────────────────────────────┐
    notafss     │ Service Calcul  (SOAP)         │
                │ Jakarta XML Web Services + JAXB│
                │ Endpoint.publish :8081         │
                └────────────────────────────────┘
```

| Service | Responsabilité | Technologie | Pourquoi ce choix |
|---|---|---|---|
| **Calcul** | calcul officiel : moyenne, mention, décision **+ score d'un étudiant pour une offre** (`calculerScore`) | SOAP (Jakarta XML WS + JAXB) | contrat strict (WSDL), erreurs normalisées (SOAP Fault), même calcul pour tous les clients |
| **Notes** | étudiants, matières, notes (CRUD) **+ compétences, langues, certificats, offres, classement** + IHM | REST (Jersey) + JPA/Hibernate + MySQL | ressources simples, JSON léger, verbes HTTP |
| **Relevés** | relevé officiel **et CV d'employabilité**, interopérables | REST + XML (JAXB, XSD, XPath) | documents vérifiables par un schéma et interrogeables |

### Règles de l'employabilité

1. **Profil** : % d'une compétence = moyenne pondérée des notes des matières qui l'alimentent × 5 (ex. JEE302 → JAVA, PRG201 → C). Une compétence sans note est « non évaluée ».
2. **Score** (service SOAP, dans l'ordre) : validation (poids de 1 à 100, somme = 100) → seuil de langue éliminatoire → règle de type (**stage** : compétences transversales retirées et poids ramenés à 100 ; **emploi** : tout compte) → base = Σ poids × % → + bonus des certificats, plafonné à 100.
3. **Classement** (service Notes) : tri par score, départage par moyenne générale puis matricule. Les `places` premiers avec un score ≥ 50 sont **retenus**, les autres ≥ 50 vont en **liste d'attente**, sous 50 ils sont **non retenus**, et sans le niveau de langue ils sont **éliminés**.

Chaque service suit les couches du cours : `model` → `metier` → `service` → `serveur` (+ `dao` pour JPA).
Le service Relevés **n'accède pas à la base** : il demande les données au service Notes (couplage faible).

## Contenu du dépôt

```
NotaFSS/
├── database/notafss.sql    création de la base + contraintes + jeu de test
├── xml/                    plan_etudes.xml/.xsd, releve_exemple.xml, releve.xsd, cv_exemple.xml, cv.xsd, requetes_xpath.md, XmlDemo.java
├── service-calcul/         SOAP : ICalculWS, CalculWS, CalculMoyenne, CalculScore, DemandeScore/ResultatScore (JAXB), 2 exceptions @WebFault
├── client-calcul/          proxy SOAP généré par wsimport + ClientConsole
├── service-notes/          REST + JPA + IHM web (src/main/webapp)
├── service-releves/        REST + JAXB + XSD + XPath (relevé et CV)
├── tests/                  collection Postman (48 requêtes) + requêtes SoapUI
├── presentation/           présentation du projet
└── docs/                   conception, plan, captures, script de la vidéo
```

## Prérequis

| Outil | Version |
|---|---|
| JDK | 17 ou plus (recommandé : **21**) – `java -version` |
| Maven | intégré à IntelliJ (ou 3.8+) |
| Apache Tomcat | **10.1 ou 11** (packages `jakarta.*` ; Tomcat 9 ne convient pas) |
| MySQL | XAMPP (MySQL/MariaDB), utilisateur `root`, mot de passe vide |
| Postman, SoapUI | pour les tests |

Autres identifiants MySQL : définir `DB_URL`, `DB_USER`, `DB_PASS` avant de lancer Tomcat.

## Installation et lancement (dans cet ordre)

1. **Base de données.** Démarrer MySQL dans XAMPP, puis importer le script :
   ```bash
   mysql --default-character-set=utf8mb4 -u root < database/notafss.sql
   ```
   (ou phpMyAdmin → Importer → `database/notafss.sql`)

2. **Service Calcul (SOAP).** Dans IntelliJ, lancer `service-calcul/.../serveur/ServeurJWS.java`, ou :
   ```bash
   cd service-calcul && mvn compile exec:java
   ```
   Vérifier : http://localhost:8081/NotaFSS/CalculService?wsdl. Laisser tourner.

3. **Proxy client (wsimport).** Avec le service Calcul **lancé** (à refaire après toute modification du contrat SOAP, par exemple l'ajout de `calculerScore`) :
   ```bash
   cd client-calcul && mvn clean install
   ```
   Le proxy est généré à partir du WSDL et installé dans le dépôt Maven local.
   Démo console : `mvn exec:java` → moyenne 14.13 – Bien – Admis, puis une SOAP Fault ; score de stage 85.8, puis la faute `CriteresInvalides`.

4. **Services REST (.war).**
   ```bash
   cd service-notes   && mvn clean package     # target/notafss-notes.war
   cd service-releves && mvn clean package     # target/notafss-releves.war
   ```
   Copier les deux `.war` dans `<TOMCAT>/webapps/`, puis lancer `<TOMCAT>/bin/startup.bat`.

5. **Interface web** : http://localhost:8080/notafss-notes/

| Ressource | URL |
|---|---|
| IHM | http://localhost:8080/notafss-notes/ |
| API Notes | http://localhost:8080/notafss-notes/api/etudiants, /matieres, /notes |
| Résultat (REST → SOAP) | http://localhost:8080/notafss-notes/api/etudiants/1/resultat |
| Relevé XML | http://localhost:8080/notafss-releves/api/releves/1 |
| XPath | http://localhost:8080/notafss-releves/api/releves/1/xpath?expr=count(//matiere) |
| Classement d'une offre (REST → SOAP) | http://localhost:8080/notafss-notes/api/offres/1/classement |
| CV XML | http://localhost:8080/notafss-releves/api/cv/1 |
| WSDL / XSD | http://localhost:8081/NotaFSS/CalculService?wsdl / ?xsd=1 |

## API REST du service Notes

| Verbe | URI | Rôle | Codes |
|---|---|---|---|
| GET | `/api/etudiants?q=` | liste / recherche | 200 |
| GET | `/api/etudiants/{id}` | un étudiant | 200, 404 |
| POST | `/api/etudiants` | créer | 201 + `Location`, 400, 409 |
| PUT | `/api/etudiants/{id}` | modifier | 200, 400, 404, 409 |
| DELETE | `/api/etudiants/{id}` | supprimer (et ses notes) | 204, 404 |
| GET/POST/PUT/DELETE | `/api/matieres[/{id}]` | CRUD matières | idem |
| GET | `/api/notes?etudiantId=` | notes (filtre) | 200 |
| POST/PUT/DELETE | `/api/notes[/{id}]` | CRUD notes | 201/200/204, 400, 404, 409 |
| GET | `/api/etudiants/{id}/notes` | notes d'un étudiant | 200, 404 |
| GET | `/api/etudiants/{id}/resultat` | moyenne via **SOAP** | 200, 404, 422, 503 |
| GET | `/api/competences` | compétences et matières rattachées | 200 |
| GET | `/api/etudiants/{id}/competences` | profil : compétences en %, langues, certificats | 200, 404 |
| GET/POST/DELETE | `/api/etudiants/{id}/langues[/{langue}]` | langues (niveau A1 à C2) | 200/201/204, 400, 404, 409 |
| GET/POST/DELETE | `/api/etudiants/{id}/certificats[/{certId}]` | certificats obtenus | 200/201/204, 400, 404, 409 |
| GET | `/api/certificats` | référentiel des certificats | 200 |
| GET/POST/PUT/DELETE | `/api/offres[/{id}]` | offres avec critères et bonus | 200/201/204, 400, 404, 409, **422** (poids ≠ 100) |
| GET | `/api/offres/{id}/classement` | classement via **SOAP** `calculerScore` | 200, 404, 422, 503 |
| GET | `/api/etudiants/{id}/offres` | offres avec le score de l'étudiant | 200, 404, 503 |

Service Relevés : `GET /api/releves/{id}` et `GET /api/cv/{id}` (XML), `…/xpath?expr=` et `…/requetes` (JSON).

Erreurs toujours en JSON : `{"status":409,"erreur":"Conflict","message":"…"}`.

| CRUD | HTTP | DAO / JPA | SQL |
|---|---|---|---|
| Create | POST | `save()` → `persist` | INSERT |
| Read | GET | `findById()` / `findAll()` → `find` / requête | SELECT |
| Update | PUT | `update()` → `merge` | UPDATE |
| Delete | DELETE | `delete()` → `remove` | DELETE |

## Tests

| Quoi | Comment |
|---|---|
| Tests unitaires (métier, XSD, XPath) | `mvn test` dans `service-calcul` (23), `service-notes` (59), `service-releves` (22) |
| Livrables XML | `cd xml && java XmlDemo.java` → « TOUT EST CONFORME » |
| SOAP | SoapUI + `tests/soapui/` (voir `tests/soapui/README.md`) |
| REST | Postman → Import `tests/NotaFSS.postman_collection.json` → *Run collection* |

## Dépannage

| Symptôme | Cause / solution |
|---|---|
| `client-calcul` : erreur wsimport / WSDL introuvable | lancer d'abord `ServeurJWS` (étape 2) |
| `service-notes` : `client-calcul:1.0` introuvable | faire `mvn install` dans `client-calcul` (étape 3) |
| Toutes les URL en 404 sous Tomcat | Tomcat 9 (javax) au lieu de 10/11, ou `.war` mal copié |
| HTTP 500 « Erreur de base de données » | MySQL arrêté ou script `notafss.sql` non exécuté |
| HTTP 503 « Service Calcul indisponible » | `ServeurJWS` arrêté |
| Port 8081 déjà utilisé | arrêter l'ancien `ServeurJWS` |
| `service-notes` : `calculerScore` introuvable à la compilation | régénérer le proxy : `ServeurJWS` lancé, puis `mvn clean install` dans `client-calcul` |
| HTTP 422 « critères » sur une offre | la somme des poids doit valoir exactement 100 % |
| Classement : HTTP 503 « Service Calcul indisponible » | `ServeurJWS` arrêté : le score n'est calculé que par le service SOAP |
| Erreur Hibernate « Table 'competences' doesn't exist » | ancien schéma : réimporter `database/notafss.sql` |

## Répartition du travail

| Mohamed Yassine Essafi – SOAP & XML | Ahmed Salah – REST, BD & IHM |
|---|---|
| Service Calcul (SOAP, JAXB, SOAP Fault) | Service Notes (REST, JPA, DAO, CRUD) |
| Client proxy wsimport, tests SoapUI | Script SQL, tests Postman |
| Service Relevés (JAXB, XSD, XPath), dossier `xml/` | Interface web |
| Employabilité : opération SOAP `calculerScore` et ses règles | Employabilité : tables, ressources REST, profil et classement |
| CV XML : `cv.xsd`, JAXB, requêtes XPath | IHM « Campus clair » : compétences, offres, classement, mon espace |

Travail commun : choix du sujet, architecture, intégration, présentation, vidéo.
