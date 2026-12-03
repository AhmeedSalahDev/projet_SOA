#!/bin/bash
# Vérifications statiques du dépôt (exécutables sans Maven ni Tomcat)
ok=0
W=service-notes/src/main/webapp
# 1. jaxws-rt (apporté par client-calcul) ne doit pas bloquer le démarrage du war dans Tomcat
grep -q 'containerSciFilter="WSServletContainerInitializer"' $W/META-INF/context.xml 2>/dev/null || { echo "ECHEC : META-INF/context.xml sans containerSciFilter"; ok=1; }
grep -q '<endpoints' $W/WEB-INF/sun-jaxws.xml 2>/dev/null || { echo "ECHEC : WEB-INF/sun-jaxws.xml absent"; ok=1; }
# 2. le script SQL doit forcer l'UTF-8 de la connexion (accents)
head -15 database/notafss.sql | grep -q '^SET NAMES utf8mb4;' || { echo "ECHEC : SET NAMES utf8mb4 absent du script SQL"; ok=1; }
# 3. extension employabilité : schéma, référentiels et cohérence des offres
python3 - <<'PY' || ok=1
import re,sys
s=open("database/notafss.sql",encoding="utf-8").read()
err=[]
for t in ["competences","langues_etudiant","certificats","certificats_etudiant","offres","criteres","offre_certificats"]:
    if not re.search(r"CREATE TABLE "+t+r"\s*\(",s): err.append("table "+t+" absente")
if "competence_id" not in s.split("CREATE TABLE matieres")[1].split(";")[0] if "CREATE TABLE matieres" in s else True: err.append("matieres.competence_id absent")
if "'PRG201'" not in s: err.append("matière PRG201 absente")
comp=re.findall(r"\('(JAVA|XML|BD|RES|GL|C|ANG)',\s*'[^']*',\s*(TRUE|FALSE)\)",s)
if sorted(c for c,_ in comp)!=sorted("JAVA XML BD RES GL C ANG".split()): err.append("compétences incomplètes : %s"%comp)
if ("ANG","TRUE") not in comp: err.append("ANG non transversale")
for ref in ["OFF-2027-014","OFF-2027-021","OFF-2027-030"]:
    if "'"+ref+"'" not in s: err.append("offre "+ref+" absente")
m=re.search(r"INSERT INTO criteres[^;]*;",s)
if not m: err.append("aucun critère")
else:
    som={}
    for o,c,pd in re.findall(r"\((\d+),\s*(\d+),\s*(\d+)\)",m.group(0)): som[o]=som.get(o,0)+int(pd)
    for o,v in som.items():
        if v!=100: err.append("offre %s : somme des poids %d"%(o,v))
    if len(som)!=3: err.append("critères pour %d offres"%len(som))
for e in err: print("ECHEC :",e)
sys.exit(1 if err else 0)
PY
# 4. collection Postman : au moins 42 requêtes, chacune vérifie un code HTTP
python3 - <<'PY' || ok=1
import json,sys
c=json.load(open("tests/NotaFSS.postman_collection.json",encoding="utf-8"))
req=[r for g in c["item"] for r in g["item"]]
sans=[r["name"] for r in req if not any("have.status" in l for e in r.get("event",[]) for l in e["script"]["exec"])]
if len(req)<42: print("ECHEC : %d requêtes Postman (42 attendues)"%len(req)); sys.exit(1)
if sans: print("ECHEC : requêtes sans test de statut :",sans); sys.exit(1)
print(len(req),"requêtes Postman valides")
PY
# 5. revue finale : OffreDAO ne renvoie pas de proxys Hibernate non initialisés (LazyInitializationException)
grep -q 'em.getReference' service-notes/src/main/java/fss/notafss/notes/dao/OffreDAO.java && { echo "ECHEC : OffreDAO utilise em.getReference (proxy non initialisé après fermeture)"; ok=1; }
# 6. revue finale : la collection Postman suit le jeu de test (PRG201 : moyenne d'Essafi = 15,8)
grep -q '15.92' tests/NotaFSS.postman_collection.json && { echo "ECHEC : moyenne 15.92 périmée dans Postman (attendu 15.8)"; ok=1; }
grep -q '"PUT offre' tests/NotaFSS.postman_collection.json || { echo "ECHEC : aucune requête PUT /offres dans Postman"; ok=1; }
[ $ok -eq 0 ] && echo "Vérifications de déploiement : OK"
exit $ok
