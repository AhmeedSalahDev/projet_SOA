# Tests SoapUI – service Calcul

1. Lancer le service Calcul (`service-calcul`, classe `ServeurJWS`).
2. SoapUI → **File → New SOAP Project** → *Initial WSDL* : `http://localhost:8081/NotaFSS/CalculService?wsdl`.
3. SoapUI génère une requête par opération (`calculerMoyenne`, `determinerMention`, `calculerScore`) sous `CalculPortBinding`.
4. Coller le contenu d'un des fichiers ci-dessous dans la requête, puis ▶.

| Fichier | Résultat attendu |
|---|---|
| `calculerMoyenne.xml` | `<moyenne>14.13</moyenne>`, `<mention>Bien</mention>`, `<decision>Admis</decision>`, `<totalCoefficients>8.0</totalCoefficients>` |
| `calculerMoyenne_fault.xml` | **SOAP Fault** : `faultcode` = `S:Server`, `faultstring` = « Note invalide en SOA301 : 25.0 (attendu entre 0 et 20). », `<detail>` contient `NotesInvalides` (statut HTTP 500) |
| `determinerMention.xml` | `<mention>Bien</mention>` |
| `calculerScore.xml` | stage, Anglais transversal ignoré : `<score>85.8</score>`, `<base>80.8</base>`, `<bonus>5.0</bonus>`, `<elimine>false</elimine>` ; le `<detail>` de ANG contient `<retire>true</retire>` et le `<poidsEffectif>` de JAVA vaut 38.9 |
| `calculerScore_fault.xml` | **SOAP Fault** `CriteresInvalides` : « La somme des poids doit valoir 100 (actuellement 90) » |

Assertions conseillées (onglet *Assertions*) : *SOAP Response*, *Not SOAP Fault* (cas normal), *SOAP Fault* (cas d'erreur), *XPath Match* `//moyenne = 14.13`.
Pour `calculerScore` : *XPath Match* `//score = 85.8` et `//detail[competence='ANG']/retire = 'true'`.
