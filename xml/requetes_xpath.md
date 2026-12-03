# Requêtes XPath – NotaFSS

Les deux documents XML du projet sont interrogés avec XPath 1.0 (API JAXP `javax.xml.xpath`).
Exécution : `cd xml && java XmlDemo.java` (sortie complète dans `sortie_demo.txt`).

## Sur `plan_etudes.xml`

| N° | Besoin | Expression | Résultat |
|---|---|---|---|
| Q1 | Intitulés des matières du semestre 5 | `/planEtudes/semestres/semestre[@numero='5']/matiere/nom` | Architecture SOA et services web, Java EE, Bases de données avancées |
| Q2 | Matières de coefficient ≥ 3 | `//matiere[@coefficient >= 3]/@code` | SOA301, JEE302 |
| Q3 | Total des crédits (fonction `sum`) | `sum(//matiere/@credits)` | 30 |
| Q4 | Nombre de matières (fonction `count`) | `count(//matiere)` | 6 |
| Q5 | Matières d'un enseignant (jointure par la clé `@enseignant`) | `//matiere[@enseignant = //enseignant[nom='Ben Ali']/@id]/@code` | SOA301, GLO306 |
| Q6 | Volume de TP d'une matière | `//matiere[@code='SOA301']/volumeHoraire/@tp` | 21 |

## Sur `releve_exemple.xml` (et tout relevé produit par le service Relevés)

| N° | Besoin | Expression | Résultat |
|---|---|---|---|
| Q7 | Nom complet (fonction `concat`) | `concat(/releve/etudiant/prenom, ' ', /releve/etudiant/nom)` | Mohamed Yassine Essafi |
| Q8 | Matières avec une note ≥ 16 | `//matiere[note >= 16]/@code` | ANG305, GLO306, JEE302, SOA301 |
| Q9 | Meilleure note (aucune note plus grande) | `//matiere[not(note < //matiere/note)]/nom` | Anglais |
| Q10 | Mention et décision | `concat(//resultat/mention, ' – ', //resultat/decision)` | Bien – Admis |

## Requêtes sur le CV d'employabilité (`cv_exemple.xml`)

| N° | Question | Expression XPath | Résultat |
|---|---|---|---|
| Q11 | Compétences à 80 % ou plus | `//competence[pourcentage >= 80]/@code` | JAVA, XML, GL, ANG |
| Q12 | Niveau d'anglais | `//langue[. = 'Anglais']/@niveau` | B2 |
| Q13 | Nombre de certificats | `count(//certificat)` | 2 |
| Q14 | Meilleure compétence non transversale | `//competence[@transversale='false' and not(pourcentage < //competence[@transversale='false']/pourcentage)]/nom` | XML et services web |
| — | Compétences non évaluées | `//competence[@evaluee = 'false']/nom` | (aucune pour cet étudiant) |

Le service Relevés expose ces requêtes sur le CV : `GET /notafss-releves/api/cv/{id}/requetes` et `GET /notafss-releves/api/cv/{id}/xpath?expr=…`.

## Dans l'application

Le service Relevés expose les mêmes mécanismes en REST :

- `GET /notafss-releves/api/releves/{id}/xpath?expr=//matiere[note>=10]/@code` → requête libre (JSON) ;
- `GET /notafss-releves/api/releves/{id}/requetes` → requêtes prédéfinies avec leurs résultats ;
- une expression invalide (ex. `//matiere[`) renvoie **400 Bad Request**.

## Contraintes vérifiées par les XSD

| Fichier | Contrainte | Mécanisme XSD |
|---|---|---|
| `releve.xsd` | note entre 0 et 20, 2 décimales | `minInclusive`, `maxInclusive`, `fractionDigits` |
| `releve.xsd` | mention / décision / statut parmi une liste | `enumeration` |
| `releve.xsd` | matricule = 8 chiffres, code matière = `SOA301` | `pattern` |
| `releve.xsd` | une matière une seule fois | `xs:unique` |
| `plan_etudes.xsd` | coefficient 1–5, crédits ≤ 10, semestre 1–6 | `positiveInteger` + bornes |
| `plan_etudes.xsd` | identifiants uniques (enseignant, matière) | `xs:key` |
| `plan_etudes.xsd` | une matière cite un enseignant existant | `xs:keyref` |
| `cv.xsd` | pourcentage de compétence entre 0 et 100, 1 décimale | `minInclusive`, `maxInclusive`, `fractionDigits` |
| `cv.xsd` | niveau de langue A1 à C2 (CECRL) | `enumeration` |
| `cv.xsd` | une compétence, une langue, un certificat une seule fois | `xs:unique` |
