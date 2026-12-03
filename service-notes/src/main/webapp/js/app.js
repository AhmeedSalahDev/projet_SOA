/*
 * NotaFSS – interface web (remplace la console).
 * Chaque vue consomme les services REST et affiche résultats et erreurs de façon claire.
 */
const $ = (sel) => document.querySelector(sel);
const vue = $('#vue');

const ICONES = { accueil: 'Tableau de bord', etudiants: 'Étudiants', matieres: 'Matières',
                 notes: 'Notes', resultats: 'Résultats', releve: 'Relevé XML' };
const SOUS_TITRES = {
    accueil: 'Vue d\'ensemble de la plateforme et état des trois services',
    etudiants: 'CRUD des étudiants · ressource REST /api/etudiants',
    matieres: 'CRUD des matières · ressource REST /api/matieres',
    notes: 'CRUD des notes · ressource REST /api/notes',
    resultats: 'Moyenne, mention et décision calculées par le service SOAP',
    releve: 'Relevé officiel en XML (JAXB + XSD) et requêtes XPath'
};

// ------------------------------------------------------------------ utilitaires
const echap = (s) => String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const fmt = (n) => Number(n).toLocaleString('fr-FR', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

function alerte(message, type = 'erreur') {
    const a = $('#alerte');
    a.className = 'alerte ' + type;
    a.innerHTML = message;
    clearTimeout(alerte.t);
    alerte.t = setTimeout(() => a.classList.add('cache'), type === 'erreur' ? 8000 : 3500);
}

/** Affiche une erreur HTTP de façon lisible : code, signification, message du serveur. */
function erreur(e) {
    const sens = { 0: 'Connexion impossible', 400: 'Requête invalide', 404: 'Introuvable', 409: 'Conflit',
                   422: 'Refusé par le service Calcul', 500: 'Erreur serveur', 502: 'Réponse invalide',
                   503: 'Service indisponible' };
    alerte(`<b>HTTP ${e.status ?? '?'} – ${sens[e.status] || 'Erreur'}</b><br>${echap(e.message ?? e)}`, 'erreur');
}

function succes(message) { alerte('✔ ' + echap(message), 'succes'); }

function vide(texte) { return `<div class="vide">${texte}</div>`; }

function badgeDecision(d) { return `<span class="badge ${d === 'Admis' ? 'ok' : 'ko'}">${echap(d)}</span>`; }

function classeNote(n) { return n >= 14 ? 'note-haute' : n >= 10 ? 'note-moy' : 'note-basse'; }

/** Fenêtre de formulaire générique. champs = [{nom, label, type, valeur, options, min, max, step, requis}] */
function formulaire(titre, champs, onValider) {
    $('#modale-titre').textContent = titre;
    const form = $('#modale-form');
    form.innerHTML = champs.map(c => {
        const attrs = `name="${c.nom}" id="f-${c.nom}" ${c.requis !== false ? 'required' : ''}
                       ${c.min !== undefined ? `min="${c.min}"` : ''} ${c.max !== undefined ? `max="${c.max}"` : ''}
                       ${c.step ? `step="${c.step}"` : ''} ${c.pattern ? `pattern="${c.pattern}" title="${c.aide || ''}"` : ''}
                       ${c.desactive ? 'disabled' : ''}`;
        const champ = c.options
            ? `<select ${attrs}>${c.options.map(o => `<option value="${o.v}" ${o.v == c.valeur ? 'selected' : ''}>${echap(o.t)}</option>`).join('')}</select>`
            : `<input type="${c.type || 'text'}" value="${echap(c.valeur ?? '')}" ${attrs}>`;
        return `<label for="f-${c.nom}">${c.label}</label>${champ}${c.aide ? `<small>${c.aide}</small>` : ''}`;
    }).join('') + `<div class="actions"><button type="button" class="btn secondaire" id="annuler">Annuler</button>
                   <button type="submit" class="btn">Enregistrer</button></div>`;
    $('#modale').classList.remove('cache');
    $('#annuler').onclick = fermerModale;
    form.onsubmit = async (ev) => {
        ev.preventDefault();
        const donnees = Object.fromEntries(new FormData(form).entries());
        try {
            await onValider(donnees);
            fermerModale();
        } catch (e) {
            erreur(e); // le formulaire reste ouvert : l'utilisateur corrige sans tout ressaisir
        }
    };
}

function fermerModale() { $('#modale').classList.add('cache'); }

async function confirmer(message, action) {
    if (window.confirm(message)) {
        try { await action(); } catch (e) { erreur(e); }
    }
}

// ------------------------------------------------------------------ navigation
let vueCourante = 'accueil';

function afficher(nom) {
    vueCourante = nom;
    document.querySelectorAll('#menu a').forEach(a => a.classList.toggle('actif', a.dataset.vue === nom));
    $('#titre').textContent = ICONES[nom];
    $('#sous-titre').textContent = SOUS_TITRES[nom];
    vue.innerHTML = '<div class="chargement">Chargement…</div>';
    VUES[nom]().catch(erreur);
}

document.querySelectorAll('#menu a').forEach(a => a.onclick = () => afficher(a.dataset.vue));

// ------------------------------------------------------------------ vues
const VUES = {

    async accueil() {
        const [etudiants, matieres, notes] = await Promise.all([API.etudiants(), API.matieres(), API.notes()]);
        const moyenneGen = notes.length ? notes.reduce((s, n) => s + n.valeur, 0) / notes.length : 0;
        vue.innerHTML = `
          <div class="cartes">
            <div class="carte kpi"><div class="kpi-val">${etudiants.length}</div><div class="kpi-lab">Étudiants</div></div>
            <div class="carte kpi"><div class="kpi-val">${matieres.length}</div><div class="kpi-lab">Matières</div></div>
            <div class="carte kpi"><div class="kpi-val">${notes.length}</div><div class="kpi-lab">Notes saisies</div></div>
            <div class="carte kpi"><div class="kpi-val">${fmt(moyenneGen)}</div><div class="kpi-lab">Moyenne des notes</div></div>
          </div>
          <h3>État des services</h3>
          <div class="cartes services-etat">
            <div class="carte etat" id="etat-notes"><i class="pastille rest"></i><b>Service Notes</b><span>REST · JAX-RS + JPA/MySQL</span><em>…</em></div>
            <div class="carte etat" id="etat-calcul"><i class="pastille soap"></i><b>Service Calcul</b><span>SOAP · Jakarta XML WS + JAXB</span><em>…</em></div>
            <div class="carte etat" id="etat-releves"><i class="pastille xml"></i><b>Service Relevés</b><span>REST · XML, XSD, XPath</span><em>…</em></div>
          </div>
          <p class="muted">Le navigateur parle aux services REST ; le service Notes appelle le service Calcul en SOAP via un proxy généré par wsimport.</p>`;
        const etat = (id, ok, texte) => { const e = $('#' + id); e.classList.add(ok ? 'en-ligne' : 'hors-ligne'); e.querySelector('em').textContent = texte; };
        etat('etat-notes', true, `En ligne · ${etudiants.length} étudiants`);
        const premier = etudiants[0];
        if (premier) {
            API.resultat(premier.id).then(() => etat('etat-calcul', true, 'En ligne · moyenne calculée'))
                .catch(e => etat('etat-calcul', e.status === 404, e.status === 404 ? 'En ligne' : `Indisponible (HTTP ${e.status})`));
            API.requetesXpath(premier.id).then(() => etat('etat-releves', true, 'En ligne · relevé valide'))
                .catch(e => etat('etat-releves', false, `Indisponible (HTTP ${e.status})`));
        }
    },

    async etudiants() {
        const etudiants = await API.etudiants(rechercheCourante);
        vue.innerHTML = `
          <div class="barre">
            <input id="recherche" type="search" placeholder="Rechercher (nom, prénom, matricule)…">
            <button class="btn" id="ajouter">+ Nouvel étudiant</button>
          </div>
          ${etudiants.length ? `<table>
            <thead><tr><th>Matricule</th><th>Nom</th><th>Prénom</th><th>Email</th><th class="droite">Actions</th></tr></thead>
            <tbody>${etudiants.map(e => `<tr>
              <td class="mono">${echap(e.matricule)}</td><td>${echap(e.nom)}</td><td>${echap(e.prenom)}</td>
              <td>${echap(e.email)}</td>
              <td class="droite">
                <button class="lien" data-res="${e.id}">Résultat</button>
                <button class="lien" data-mod="${e.id}">Modifier</button>
                <button class="lien danger" data-sup="${e.id}">Supprimer</button></td></tr>`).join('')}
            </tbody></table>` : vide('Aucun étudiant trouvé.')}`;
        const champs = (e = {}) => [
            { nom: 'matricule', label: 'Matricule', valeur: e.matricule, pattern: '[0-9]{8}', aide: '8 chiffres' },
            { nom: 'nom', label: 'Nom', valeur: e.nom },
            { nom: 'prenom', label: 'Prénom', valeur: e.prenom },
            { nom: 'email', label: 'Email', type: 'email', valeur: e.email }];
        $('#ajouter').onclick = () => formulaire('Nouvel étudiant', champs(), async d => {
            const cree = await API.creerEtudiant(d);
            succes(`Étudiant ${cree.prenom} ${cree.nom} créé (id ${cree.id}).`);
            VUES.etudiants();
        });
        const r = $('#recherche');
        r.value = rechercheCourante;
        r.oninput = () => {
            rechercheCourante = r.value;
            clearTimeout(r.t);
            r.t = setTimeout(() => VUES.etudiants().then(() => { const n = $('#recherche'); n.focus(); n.setSelectionRange(n.value.length, n.value.length); }), 350);
        };
        vue.querySelectorAll('[data-mod]').forEach(b => b.onclick = () => {
            const e = etudiants.find(x => x.id == b.dataset.mod);
            formulaire(`Modifier ${e.prenom} ${e.nom}`, champs(e), async d => {
                await API.modifierEtudiant(e.id, d);
                succes('Étudiant modifié.');
                VUES.etudiants();
            });
        });
        vue.querySelectorAll('[data-sup]').forEach(b => b.onclick = () => {
            const e = etudiants.find(x => x.id == b.dataset.sup);
            confirmer(`Supprimer ${e.prenom} ${e.nom} et toutes ses notes ?`, async () => {
                await API.supprimerEtudiant(e.id);
                succes('Étudiant supprimé (HTTP 204).');
                VUES.etudiants();
            });
        });
        vue.querySelectorAll('[data-res]').forEach(b => b.onclick = () => { etudiantChoisi = b.dataset.res; afficher('resultats'); });
    },

    async matieres() {
        const matieres = await API.matieres();
        vue.innerHTML = `
          <div class="barre"><span class="muted">${matieres.length} matières</span><button class="btn" id="ajouter">+ Nouvelle matière</button></div>
          ${matieres.length ? `<table>
            <thead><tr><th>Code</th><th>Matière</th><th>Coefficient</th><th class="droite">Actions</th></tr></thead>
            <tbody>${matieres.map(m => `<tr>
              <td class="mono">${echap(m.code)}</td><td>${echap(m.nom)}</td><td><span class="coef">× ${m.coefficient}</span></td>
              <td class="droite"><button class="lien" data-mod="${m.id}">Modifier</button>
                  <button class="lien danger" data-sup="${m.id}">Supprimer</button></td></tr>`).join('')}
            </tbody></table>` : vide('Aucune matière.')}`;
        const champs = (m = {}) => [
            { nom: 'code', label: 'Code', valeur: m.code, pattern: '[A-Za-z]{3}[0-9]{3}', aide: 'Ex. SOA301 (3 lettres + 3 chiffres)' },
            { nom: 'nom', label: 'Intitulé', valeur: m.nom },
            { nom: 'coefficient', label: 'Coefficient', type: 'number', min: 1, max: 5, step: 0.5, valeur: m.coefficient ?? 1 }];
        const conv = d => ({ ...d, coefficient: Number(d.coefficient) });
        $('#ajouter').onclick = () => formulaire('Nouvelle matière', champs(), async d => {
            await API.creerMatiere(conv(d)); succes('Matière créée (HTTP 201).'); VUES.matieres();
        });
        vue.querySelectorAll('[data-mod]').forEach(b => b.onclick = () => {
            const m = matieres.find(x => x.id == b.dataset.mod);
            formulaire(`Modifier ${m.code}`, champs(m), async d => {
                await API.modifierMatiere(m.id, conv(d)); succes('Matière modifiée.'); VUES.matieres();
            });
        });
        vue.querySelectorAll('[data-sup]').forEach(b => b.onclick = () => {
            const m = matieres.find(x => x.id == b.dataset.sup);
            confirmer(`Supprimer ${m.code} – ${m.nom} et les notes associées ?`, async () => {
                await API.supprimerMatiere(m.id); succes('Matière supprimée.'); VUES.matieres();
            });
        });
    },

    async notes() {
        const [etudiants, matieres] = await Promise.all([API.etudiants(), API.matieres()]);
        const filtre = $('#filtre')?.value || '';
        const notes = await API.notes(filtre);
        vue.innerHTML = `
          <div class="barre">
            <select id="filtre"><option value="">Tous les étudiants</option>
              ${etudiants.map(e => `<option value="${e.id}" ${e.id == filtre ? 'selected' : ''}>${echap(e.nom)} ${echap(e.prenom)}</option>`).join('')}
            </select>
            <button class="btn" id="ajouter">+ Saisir une note</button>
          </div>
          ${notes.length ? `<table>
            <thead><tr><th>Étudiant</th><th>Matière</th><th>Coef.</th><th>Note /20</th><th class="droite">Actions</th></tr></thead>
            <tbody>${notes.map(n => `<tr>
              <td>${echap(n.etudiant)}</td><td><span class="mono">${echap(n.matiereCode)}</span> ${echap(n.matiere)}</td>
              <td>${n.coefficient}</td><td><span class="note ${classeNote(n.valeur)}">${fmt(n.valeur)}</span></td>
              <td class="droite"><button class="lien" data-mod="${n.id}">Modifier</button>
                  <button class="lien danger" data-sup="${n.id}">Supprimer</button></td></tr>`).join('')}
            </tbody></table>` : vide('Aucune note pour cette sélection.')}`;
        $('#filtre').onchange = () => VUES.notes();
        $('#ajouter').onclick = () => formulaire('Saisir une note', [
            { nom: 'etudiantId', label: 'Étudiant', valeur: filtre, options: etudiants.map(e => ({ v: e.id, t: `${e.nom} ${e.prenom} (${e.matricule})` })) },
            { nom: 'matiereId', label: 'Matière', options: matieres.map(m => ({ v: m.id, t: `${m.code} – ${m.nom} (coef ${m.coefficient})` })) },
            { nom: 'valeur', label: 'Note sur 20', type: 'number', min: 0, max: 20, step: 0.25 }
        ], async d => {
            await API.creerNote({ etudiantId: Number(d.etudiantId), matiereId: Number(d.matiereId), valeur: Number(d.valeur) });
            succes('Note enregistrée (HTTP 201).');
            VUES.notes();
        });
        vue.querySelectorAll('[data-mod]').forEach(b => b.onclick = () => {
            const n = notes.find(x => x.id == b.dataset.mod);
            formulaire(`Modifier la note – ${n.etudiant}, ${n.matiereCode}`, [
                { nom: 'valeur', label: 'Note sur 20', type: 'number', min: 0, max: 20, step: 0.25, valeur: n.valeur }
            ], async d => {
                await API.modifierNote(n.id, { valeur: Number(d.valeur) });
                succes('Note modifiée.');
                VUES.notes();
            });
        });
        vue.querySelectorAll('[data-sup]').forEach(b => b.onclick = () => {
            const n = notes.find(x => x.id == b.dataset.sup);
            confirmer(`Supprimer la note de ${n.etudiant} en ${n.matiereCode} ?`, async () => {
                await API.supprimerNote(n.id); succes('Note supprimée.'); VUES.notes();
            });
        });
    },

    async resultats() {
        const etudiants = await API.etudiants();
        if (!etudiants.length) { vue.innerHTML = vide('Ajoutez d\'abord un étudiant.'); return; }
        etudiantChoisi = etudiantChoisi || etudiants[0].id;
        vue.innerHTML = `
          <div class="barre">
            <select id="choix">${etudiants.map(e => `<option value="${e.id}" ${e.id == etudiantChoisi ? 'selected' : ''}>${echap(e.nom)} ${echap(e.prenom)} – ${e.matricule}</option>`).join('')}</select>
            <span class="muted">Calcul officiel délégué au service SOAP (proxy wsimport)</span>
          </div>
          <div id="resultat">${'<div class="chargement">Appel du service Calcul…</div>'}</div>`;
        $('#choix').onchange = () => { etudiantChoisi = $('#choix').value; VUES.resultats(); };
        try {
            const r = await API.resultat(etudiantChoisi);
            $('#resultat').innerHTML = `
              <div class="resultat">
                <div class="carte moyenne ${r.decision === 'Admis' ? 'admis' : 'rattrapage'}">
                  <div class="kpi-lab">Moyenne générale</div>
                  <div class="moyenne-val">${fmt(r.moyenne)}<small>/20</small></div>
                  <div class="mention">${echap(r.mention)}</div>
                  ${badgeDecision(r.decision)}
                </div>
                <div class="carte detail">
                  <h3>${echap(r.prenom)} ${echap(r.nom)} <span class="mono muted">${echap(r.matricule)}</span></h3>
                  <table><thead><tr><th>Code</th><th>Matière</th><th>Coef.</th><th>Note</th><th></th></tr></thead>
                  <tbody>${r.lignes.map(l => `<tr><td class="mono">${echap(l.code)}</td><td>${echap(l.matiere)}</td><td>${l.coefficient}</td>
                    <td><span class="note ${classeNote(l.note)}">${fmt(l.note)}</span></td>
                    <td><div class="jauge"><div style="width:${l.note * 5}%" class="${classeNote(l.note)}"></div></div></td></tr>`).join('')}
                  </tbody></table>
                </div>
              </div>`;
        } catch (e) {
            $('#resultat').innerHTML = `<div class="carte erreur-carte"><b>HTTP ${e.status}</b> – ${echap(e.message)}</div>`;
        }
    },

    async releve() {
        const etudiants = await API.etudiants();
        if (!etudiants.length) { vue.innerHTML = vide('Ajoutez d\'abord un étudiant.'); return; }
        etudiantChoisi = etudiantChoisi || etudiants[0].id;
        vue.innerHTML = `
          <div class="barre">
            <select id="choix">${etudiants.map(e => `<option value="${e.id}" ${e.id == etudiantChoisi ? 'selected' : ''}>${echap(e.nom)} ${echap(e.prenom)} – ${e.matricule}</option>`).join('')}</select>
            <button class="btn secondaire" id="telecharger">⬇ Télécharger le XML</button>
          </div>
          <div class="releve-grille">
            <div class="carte"><h3>releve_${etudiantChoisi}.xml <span class="badge ok">✔ valide (releve.xsd)</span></h3><pre id="xml" class="xml">Génération du relevé…</pre></div>
            <div class="carte">
              <h3>Requête XPath</h3>
              <form id="xpath-form" class="xpath"><input id="expr" value="//matiere[note >= 10]/@code"><button class="btn">Exécuter</button></form>
              <div id="xpath-res" class="xpath-res"></div>
              <h3>Requêtes prédéfinies</h3>
              <div id="predef" class="predef"></div>
            </div>
          </div>`;
        $('#choix').onchange = () => { etudiantChoisi = $('#choix').value; VUES.releve(); };
        let xml = '';
        try {
            xml = await API.releveXml(etudiantChoisi);
            $('#xml').innerHTML = colorerXml(xml);
        } catch (e) {
            $('#xml').textContent = `HTTP ${e.status} – ${e.message}`;
            erreur(e);
            return;
        }
        $('#telecharger').onclick = () => {
            const a = document.createElement('a');
            a.href = URL.createObjectURL(new Blob([xml], { type: 'application/xml' }));
            a.download = `releve_${etudiantChoisi}.xml`;
            a.click();
        };
        const executer = async (expr) => {
            try {
                const r = await API.xpath(etudiantChoisi, expr);
                $('#xpath-res').innerHTML = `<code>${echap(r.expression)}</code>` +
                    (r.resultats.length ? `<ul>${r.resultats.map(v => `<li>${echap(v)}</li>`).join('')}</ul>` : '<p class="muted">Aucun nœud trouvé.</p>');
            } catch (e) {
                $('#xpath-res').innerHTML = `<div class="erreur-carte"><b>HTTP ${e.status}</b> – ${echap(e.message)}</div>`;
            }
        };
        $('#xpath-form').onsubmit = (ev) => { ev.preventDefault(); executer($('#expr').value); };
        const predef = await API.requetesXpath(etudiantChoisi);
        $('#predef').innerHTML = predef.map((q, i) => `<button class="puce" data-i="${i}" title="${echap(q.expression)}">${echap(q.titre)}</button>`).join('');
        $('#predef').querySelectorAll('.puce').forEach(b => b.onclick = () => {
            $('#expr').value = predef[b.dataset.i].expression;
            executer(predef[b.dataset.i].expression);
        });
        executer($('#expr').value);
    }
};

/** Coloration syntaxique simple du XML (balises, attributs, valeurs). */
function colorerXml(xml) {
    return echap(xml)
        .replace(/(&lt;\/?)([\w:]+)/g, '$1<span class="x-tag">$2</span>')
        .replace(/([\w:]+)=(&quot;.*?&quot;)/g, '<span class="x-attr">$1</span>=<span class="x-val">$2</span>')
        .replace(/(&lt;!--[\s\S]*?--&gt;)/g, '<span class="x-com">$1</span>');
}

let etudiantChoisi = null;
let rechercheCourante = '';
afficher('accueil');
