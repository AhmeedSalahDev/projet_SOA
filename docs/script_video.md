# Capsule vidéo NotaFSS — script (≈ 8 min)

**Objectif (critère B4)** : expliquer l'architecture logicielle et justifier les choix technologiques, avec une démonstration. Le fil conducteur est la nouveauté : **des notes aux compétences, des compétences à l'embauche**.
**Orateurs** : Mohamed Yassine Essafi (Y) · Ahmed Salah (A).
**Matériel** : OBS Studio ou l'enregistreur de Windows (Win + Alt + R), micro-casque. Écran en 1920×1080, zoom du navigateur à 125 %.

## Avant d'enregistrer (checklist)

- [ ] MySQL démarré (XAMPP), script `database/notafss.sql` **réimporté** (données propres : 3 offres, langues, certificats)
- [ ] `ServeurJWS` lancé (service Calcul), puis `client-calcul` réinstallé (`mvn clean install`, pour `calculerScore`)
- [ ] Tomcat lancé avec `notafss-notes.war` et `notafss-releves.war`
- [ ] Onglets ouverts : IHM, WSDL, SoapUI (projet prêt avec `tests/soapui/calculerScore*.xml`), Postman (collection importée), IntelliJ (projet ouvert), présentation
- [ ] Notifications Windows coupées

## Déroulé

| Temps | Qui | À l'écran | Ce qu'on dit (résumé) |
|---|---|---|---|
| 0:00 – 0:30 | Y | Slide 1 (titre) | Présentation du binôme et du sujet : NotaFSS transforme les notes en employabilité, en architecture orientée services. |
| 0:30 – 1:20 | Y | Slide 4 (retour de l'enseignante) | L'avis de l'enseignante (« un peu simple ») et ses trois pistes : critères de CV en %, certificats et langues, règle du stage. Notre réponse pour chacune, et la technologie du cours qu'elle utilise. |
| 1:20 – 2:20 | A | Slide 5 (architecture) puis slide 6 | Les 3 services et ce que l'employabilité ajoute dans chacun. **Justification des choix** : SOAP pour les calculs officiels (moyenne et score), REST + MySQL pour les données (offres, langues, certificats), XML + XSD pour le relevé et le CV. Le score n'est calculé qu'à un seul endroit. Le service Relevés ne lit pas la base : couplage faible. |
| 2:20 – 3:10 | A | Slide 7 (modèle de données) | Les 7 nouvelles tables, la matière → compétence, PRG201 pour la compétence C, les contraintes (UNIQUE, CHECK, ENUM). |
| 3:10 – 4:10 | Y | Slide 8 (règles du score) ; IntelliJ : `CalculScore`, `ICalculWS` ; navigateur : `?wsdl` | Les 5 étapes du score, l'exemple 85,8. L'opération `calculerScore` dans le contrat, les classes JAXB, la `@WebFault`, le WSDL régénéré. |
| 4:10 – 4:50 | Y | SoapUI : `calculerScore.xml` puis `calculerScore_fault.xml` ; IntelliJ : proxy wsimport | Réponse 85,8 avec ANG `retire = true`, puis la **SOAP Fault** quand les poids font 90 %. Le proxy appelé par le service Notes comme une méthode locale. |
| 4:50 – 6:30 | A | IHM : Compétences → Offres (nouvelle offre, total bloqué à 90 %) → Classement (OFF-2027-014, détail du score) → Vue étudiant (Mon espace, CV XML) ; Postman : 2 requêtes | **Démo** : profil calculé à partir des notes, ajout d'une langue (201) puis doublon (409), offre refusée tant que les poids ≠ 100 % (et 422 dans Postman), classement : 2 retenus, 2 en liste d'attente, 1 éliminée, Anglais barré pour le stage. Vue étudiant : offres compatibles et CV XML. |
| 6:30 – 6:50 | A | Arrêter `ServeurJWS`, recharger le Classement | Le service Calcul est arrêté : message clair 503, l'application ne plante pas. Relancer `ServeurJWS`. |
| 6:50 – 7:20 | Y | IHM : CV XML ; requêtes XPath ; `xml/XmlDemo` | Le CV produit par JAXB et validé par `cv.xsd` ; XPath : compétences ≥ 80 %, niveau d'anglais. XmlDemo : CV faux rejeté (niveau D1). |
| 7:20 – 7:45 | Y | Slide 20 (applications réparties) | WSDL ≈ IDL, proxy wsimport ≈ stub, skeleton JAX-WS. Le classement est un appel réparti : 5 appels `calculerScore`. |
| 7:45 – 8:05 | A | Slide 21 (bilan) | Répartition du travail, dépôt GitHub, évolutions. Remerciements. |

## Phrases clés à placer (justification des choix)

- « Nous avons mis **le score en SOAP**, comme la moyenne, parce que c'est un résultat officiel : le contrat WSDL impose le format, les erreurs arrivent en SOAP Fault typée, et tous les clients obtiennent le même score. »
- « Les **offres, langues et certificats sont en REST** : ce sont des opérations simples sur des ressources, les verbes HTTP et le JSON suffisent. »
- « Le **CV est en XML validé par un XSD** car c'est un document échangé avec des entreprises : il doit pouvoir être vérifié automatiquement. »
- « Pour un **stage**, les compétences transversales comme l'Anglais sont retirées et les autres poids ramenés à 100 % ; pour un **emploi**, tout compte. C'est la règle proposée par notre enseignante. »
- « **MySQL** car nos données sont relationnelles : une offre a des critères qui pointent vers des compétences ; UNIQUE, CHECK et les clés étrangères garantissent la cohérence. »

## Montage

- Insérer un titre (5 s) et le nom de l'orateur en bas d'écran à chaque changement.
- Zoom (Ctrl + molette ou effet de montage) sur le WSDL (`calculerScore`), sur le total des poids dans le formulaire et sur le détail du score.
- Exporter en MP4 1080p, déposer le fichier ou un lien (YouTube non répertorié / Drive) avec le lien GitHub.
