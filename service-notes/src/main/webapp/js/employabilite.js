/*
 * NotaFSS – écrans « Employabilité » : compétences, offres, classement, espace étudiant.
 * Les scores ne sont jamais calculés ici : ils viennent du service Calcul (SOAP) via le service Notes.
 */
Object.assign(ICONES, { competences: 'Compétences', offres: 'Offres de stage et d\'emploi',
                        classement: 'Classement des candidats', monEspace: 'Mon espace' });
Object.assign(SOUS_TITRES, {
    competences: 'Profil calculé à partir des notes (matière → compétence) · langues CECRL · certificats',
    offres: 'Critères pondérés en %, niveau de langue exigé, certificats valorisés · ressource REST /api/offres',
    classement: 'Score officiel calculé par le service SOAP (calculerScore) · tri et places par le service Notes',
    monEspace: 'Mon profil de compétences et les offres qui me correspondent'
});

const COULEURS = { JAVA: 'var(--c-java)', XML: 'var(--c-xml)', BD: 'var(--c-bd)', RES: 'var(--c-res)',
                   GL: 'var(--c-gl)', C: 'var(--c-c)', ANG: 'var(--c-ang)' };
const couleur = (code) => COULEURS[code] || 'var(--muted)';
const NIVEAUX = ['A1', 'A2', 'B1', 'B2', 'C1', 'C2'];
const DECISIONS = { RETENU: 'Retenu', LISTE_ATTENTE: 'Liste d\'attente', NON_RETENU: 'Non retenu', ELIMINE: 'Éliminé' };
const pct = (n) => Number(n).toLocaleString('fr-FR', { minimumFractionDigits: 1, maximumFractionDigits: 1 });
const initiales = (p) => ((p.prenom || ' ')[0] + (p.nom || ' ')[0]).toUpperCase();
const couleurScore = (s) => s >= 75 ? 'var(--rest)' : s >= 50 ? 'var(--or)' : 'var(--ko)';

let mode = 'entreprise';
let offreChoisie = null;

// ------------------------------------------------------------------ vue entreprise / vue étudiant
function changerMode(nouveau) {
    mode = nouveau;
    $('#vue-entreprise').classList.toggle('actif', mode === 'entreprise');
    $('#vue-etudiant').classList.toggle('actif', mode === 'etudiant');
    document.querySelectorAll('#menu [data-mode]').forEach(el => {
        const m = el.dataset.mode;
        el.classList.toggle('masque', !(m === 'tous' || m === mode));
        el.classList.toggle('cache', !(m === 'tous' || m === mode));
    });
    $('#etudiant-courant').classList.toggle('cache', mode !== 'etudiant');
    afficher(mode === 'etudiant' ? 'monEspace' : 'accueil');
}

async function remplirEtudiantCourant() {
    try {
        const etudiants = await API.etudiants();
        if (!etudiants.length) return;
        etudiantChoisi = etudiantChoisi || etudiants[0].id;
        const sel = $('#etudiant-courant');
        sel.innerHTML = etudiants.map(e => `<option value="${e.id}" ${e.id == etudiantChoisi ? 'selected' : ''}>Connecté : ${echap(e.prenom)} ${echap(e.nom)}</option>`).join('');
        sel.onchange = () => { etudiantChoisi = sel.value; afficher(vueCourante); };
    } catch (e) { /* le tableau de bord affichera l'erreur */ }
}

$('#vue-entreprise').onclick = () => changerMode('entreprise');
$('#vue-etudiant').onclick = () => { remplirEtudiantCourant(); changerMode('etudiant'); };
changerMode('entreprise');

// ------------------------------------------------------------------ fragments réutilisables
function barresCompetences(competences) {
    return competences.map(c => `
      <div class="comp-ligne">
        <div class="comp-nom">${echap(c.nom)}${c.transversale ? '<span class="tag">transversale</span>' : ''}
          <small>${echap(c.code)} · ${c.matieres.map(echap).join(', ') || 'aucune matière'}</small></div>
        <div class="comp-barre"><i style="width:${c.pourcentage ?? 0}%;background:${couleur(c.code)}"></i></div>
        ${c.pourcentage == null ? '<div class="comp-val ne">non évaluée</div>' : `<div class="comp-val">${pct(c.pourcentage)} %</div>`}
      </div>`).join('');
}

function teteProfil(p) {
    return `<div class="profil-tete"><div class="avatar">${echap(initiales(p))}</div>
      <div><h3>${echap(p.prenom)} ${echap(p.nom)}</h3><span class="mono muted">${echap(p.matricule)} · LSI3</span></div></div>`;
}

function chipsLangues(langues, supprimable) {
    if (!langues.length) return '<p class="muted">Aucune langue renseignée.</p>';
    return `<div class="chips">${langues.map(l => `<span class="chip"><span class="niv">${echap(l.niveau)}</span>${echap(l.langue)}
      ${supprimable ? `<button type="button" title="Retirer" data-sup-langue="${echap(l.langue)}">×</button>` : ''}</span>`).join('')}</div>`;
}

function listeCertificats(certs, supprimable) {
    if (!certs.length) return '<p class="muted">Aucun certificat.</p>';
    return certs.map(c => `<div class="cert"><span class="code">${echap(c.code)}</span>
      <div><b>${echap(c.nom)}</b><span>${echap(c.organisme)}${c.annee ? ' · ' + c.annee : ''}</span></div>
      ${supprimable ? `<button type="button" title="Retirer" data-sup-cert="${c.id}">×</button>` : '<span></span>'}</div>`).join('');
}

function erreurService(e) {
    const conseil = e.status === 503 ? '<small>Démarrez le service Calcul (ServeurJWS, port 8081), puis rechargez cette vue.</small>' : '';
    return `<div class="erreur-carte"><b>HTTP ${e.status ?? '?'}</b> – ${echap(e.message)}${conseil}</div>`;
}

function selectEtudiants(etudiants, id = 'choix') {
    return `<select id="${id}">${etudiants.map(e => `<option value="${e.id}" ${e.id == etudiantChoisi ? 'selected' : ''}>${echap(e.nom)} ${echap(e.prenom)} – ${e.matricule}</option>`).join('')}</select>`;
}

// ------------------------------------------------------------------ vues
Object.assign(VUES, {

    async competences() {
        const etudiants = await API.etudiants();
        if (!etudiants.length) { vue.innerHTML = vide('Ajoutez d\'abord un étudiant.'); return; }
        etudiantChoisi = etudiantChoisi || etudiants[0].id;
        const [p, certs] = await Promise.all([API.profil(etudiantChoisi), API.certificats()]);
        const evaluees = p.competences.filter(c => c.pourcentage != null);
        vue.innerHTML = `
          <div class="barre">
            ${mode === 'entreprise' ? selectEtudiants(etudiants) : '<span></span>'}
            <span class="muted">${evaluees.length} compétences évaluées sur ${p.competences.length}</span>
          </div>
          <div class="grille-profil">
            <div class="carte">
              ${teteProfil(p)}
              <div class="sur-titre">Compétences · moyenne pondérée des notes, en %</div>
              ${barresCompetences(p.competences)}
            </div>
            <div class="pile">
              <div class="carte">
                <h3>Langues <span class="muted" style="font-weight:400;font-size:13px">niveau CECRL</span></h3>
                ${chipsLangues(p.langues, true)}
                <form class="ajout" id="form-langue">
                  <input id="langue-nom" placeholder="Langue (ex. Espagnol)" required>
                  <select id="langue-niveau">${NIVEAUX.map(n => `<option>${n}</option>`).join('')}</select>
                  <button class="btn petit">Ajouter</button>
                </form>
              </div>
              <div class="carte">
                <h3>Certificats</h3>
                ${listeCertificats(p.certificats, true)}
                <form class="ajout" id="form-cert">
                  <select id="cert-id">${certs.map(c => `<option value="${c.id}">${echap(c.code)} – ${echap(c.nom)}</option>`).join('')}</select>
                  <input id="cert-annee" type="number" min="2000" max="2030" value="2026" style="flex:0 1 90px" aria-label="Année">
                  <button class="btn petit">Ajouter</button>
                </form>
              </div>
            </div>
          </div>`;
        $('#choix')?.addEventListener('change', () => { etudiantChoisi = $('#choix').value; VUES.competences(); });
        $('#form-langue').onsubmit = async (ev) => {
            ev.preventDefault();
            try {
                await API.ajouterLangue(etudiantChoisi, { langue: $('#langue-nom').value, niveau: $('#langue-niveau').value });
                succes('Langue ajoutée (HTTP 201).'); VUES.competences();
            } catch (e) { erreur(e); }
        };
        $('#form-cert').onsubmit = async (ev) => {
            ev.preventDefault();
            try {
                await API.ajouterCertificat(etudiantChoisi, { certificatId: Number($('#cert-id').value), annee: Number($('#cert-annee').value) });
                succes('Certificat ajouté (HTTP 201).'); VUES.competences();
            } catch (e) { erreur(e); }
        };
        vue.querySelectorAll('[data-sup-langue]').forEach(b => b.onclick = async () => {
            try { await API.supprimerLangue(etudiantChoisi, b.dataset.supLangue); succes('Langue retirée.'); VUES.competences(); } catch (e) { erreur(e); }
        });
        vue.querySelectorAll('[data-sup-cert]').forEach(b => b.onclick = async () => {
            try { await API.supprimerCertificat(etudiantChoisi, b.dataset.supCert); succes('Certificat retiré.'); VUES.competences(); } catch (e) { erreur(e); }
        });
    },

    async offres() {
        const [offres, competences, certs] = await Promise.all([API.offres(), API.competences(), API.certificats()]);
        vue.innerHTML = `
          <div class="barre"><span class="muted">${offres.length} offre(s) · la somme des poids de chaque offre vaut 100 %</span>
            <button class="btn" id="ajouter-offre">+ Nouvelle offre</button></div>
          ${offres.length ? `<div class="offres-grille">${offres.map(o => carteOffre(o)).join('')}</div>` : vide('Aucune offre. Créez la première avec « Nouvelle offre ».')}`;
        $('#ajouter-offre').onclick = () => formulaireOffre(null, competences, certs);
        vue.querySelectorAll('[data-classement]').forEach(b => b.onclick = () => { offreChoisie = b.dataset.classement; afficher('classement'); });
        vue.querySelectorAll('[data-mod-offre]').forEach(b => b.onclick = () =>
            formulaireOffre(offres.find(o => o.id == b.dataset.modOffre), competences, certs));
        vue.querySelectorAll('[data-sup-offre]').forEach(b => b.onclick = () => {
            const o = offres.find(x => x.id == b.dataset.supOffre);
            confirmer(`Supprimer l'offre ${o.reference} – ${o.titre} ?`, async () => {
                await API.supprimerOffre(o.id); succes('Offre supprimée (HTTP 204).'); VUES.offres();
            });
        });
    },

    async classement() {
        const offres = await API.offres();
        if (!offres.length) { vue.innerHTML = vide('Aucune offre : créez-en une dans « Offres ».'); return; }
        offreChoisie = offreChoisie || offres[0].id;
        vue.innerHTML = `
          <div class="barre">
            <select id="choix-offre">${offres.map(o => `<option value="${o.id}" ${o.id == offreChoisie ? 'selected' : ''}>${echap(o.reference)} – ${echap(o.titre)}</option>`).join('')}</select>
            <span class="muted">Un appel SOAP <span class="mono">calculerScore</span> par étudiant</span>
          </div>
          <div id="classement-zone"><div class="chargement">Appel du service Calcul…</div></div>`;
        $('#choix-offre').onchange = () => { offreChoisie = $('#choix-offre').value; VUES.classement(); };
        let c;
        try {
            c = await API.classement(offreChoisie);
        } catch (e) {
            $('#classement-zone').innerHTML = erreurService(e);
            return;
        }
        const offre = offres.find(o => o.id == offreChoisie);
        $('#classement-zone').innerHTML = `
          <div class="carte entete-offre">
            <div>
              <span class="type ${c.type}">${c.type === 'STAGE' ? 'Stage' : 'Emploi'}</span>
              <span class="mono muted" style="margin-left:6px">${echap(c.reference)}</span>
              <h2>${echap(c.titre)}</h2>
              <span class="muted">${echap(c.entreprise)} · ${c.places} place(s) · ${exigenceLangue(offre)} · calculé le ${echap(c.calculeLe)}</span>
            </div>
            <div class="flux"><span>IHM</span>→<span class="r">REST /api/offres/${c.offreId}/classement</span>→<span class="s">SOAP calculerScore</span></div>
          </div>
          <div class="classement-grille">
            <div class="carte" style="padding:6px 8px">
              <table id="classement">
                <thead><tr><th>#</th><th>Étudiant</th><th style="text-align:right">Score</th><th>Décision</th></tr></thead>
                <tbody>${c.lignes.map((l, i) => `
                  <tr data-i="${i}" data-decision="${l.decision}">
                    <td><span class="rang ${l.decision === 'RETENU' ? 'or' : ''}">${l.rang}</span></td>
                    <td class="etu"><b>${echap(l.prenom)} ${echap(l.nom)}</b><span>${echap(l.matricule)}</span>
                      ${l.incomplet ? '<span class="drapeau">● notes incomplètes</span>' : ''}</td>
                    <td><div class="score">${l.elimine ? '<span class="muted">—</span>' :
                      `<span class="t"><i style="width:${l.score}%;background:${couleurScore(l.score)}"></i></span>`}<b>${pct(l.score)}</b></div></td>
                    <td><span class="decision ${l.decision}">${DECISIONS[l.decision]}</span></td>
                  </tr>`).join('')}
                </tbody>
              </table>
            </div>
            <div class="carte" id="detail-score"></div>
          </div>`;
        const choisir = (i) => {
            vue.querySelectorAll('#classement tbody tr').forEach(tr => tr.classList.toggle('choisi', tr.dataset.i == i));
            $('#detail-score').innerHTML = detailScore(c.lignes[i], c.type);
        };
        vue.querySelectorAll('#classement tbody tr').forEach(tr => tr.onclick = () => choisir(tr.dataset.i));
        choisir(0);
    },

    async monEspace() {
        const etudiants = await API.etudiants();
        if (!etudiants.length) { vue.innerHTML = vide('Aucun étudiant.'); return; }
        etudiantChoisi = etudiantChoisi || etudiants[0].id;
        const [p, offres] = await Promise.all([API.profil(etudiantChoisi), API.offresEtudiant(etudiantChoisi).catch(e => ({ erreur: e }))]);
        const compatibles = Array.isArray(offres) ? offres.filter(o => o.compatible).length : 0;
        vue.innerHTML = `
          <div class="espace-grille">
            <div class="carte">
              ${teteProfil(p)}
              <div class="sur-titre">Mes compétences</div>
              ${barresCompetences(p.competences)}
              <div class="sur-titre" style="margin-top:16px">Langues</div>
              ${chipsLangues(p.langues, false)}
              <div class="sur-titre" style="margin-top:16px">Certificats</div>
              ${listeCertificats(p.certificats, false)}
              <div class="actions" style="justify-content:flex-start"><button class="btn" id="voir-cv">Voir mon CV XML</button>
                <span class="muted" style="font-size:12.5px">produit par le service Relevés, validé par cv.xsd</span></div>
            </div>
            <div class="carte">
              <h3>Offres pour moi ${Array.isArray(offres) ? `<span class="muted" style="font-weight:400;font-size:13px">· ${compatibles} compatible(s) sur ${offres.length}</span>` : ''}</h3>
              <div id="mes-offres">${Array.isArray(offres) ? offres.map(carteMesOffres).join('') || vide('Aucune offre publiée.') : erreurService(offres.erreur)}</div>
              <p class="aide">Compatible = score ≥ 50 et niveau de langue atteint. Le rang dépend des autres candidats : il est visible côté entreprise.</p>
            </div>
          </div>
          <div id="cv-zone"></div>`;
        $('#voir-cv').onclick = async () => {
            $('#cv-zone').innerHTML = '<div class="chargement">Génération du CV…</div>';
            try {
                const xml = await API.cv(etudiantChoisi);
                $('#cv-zone').innerHTML = `<div class="carte"><h3>cv_${echap(p.matricule)}.xml <span class="badge ok">✔ valide (cv.xsd)</span></h3>
                  <pre id="cv-xml" class="xml">${colorerXml(xml)}</pre></div>`;
                $('#cv-zone').scrollIntoView({ behavior: 'smooth', block: 'start' });
            } catch (e) {
                $('#cv-zone').innerHTML = erreurService(e);
            }
        };
    }
});

// ------------------------------------------------------------------ offres : carte et formulaire
function exigenceLangue(o) {
    return o && o.niveauMin ? `<span class="exigence">${echap(o.langue)} ≥ <b>${echap(o.niveauMin)}</b></span>` : 'aucune exigence de langue';
}

function carteOffre(o) {
    const stage = o.type === 'STAGE';
    return `<div class="carte offre-carte">
      <div class="offre-tete"><span class="mono muted">${echap(o.reference)}</span><span class="type ${o.type}">${stage ? 'Stage' : 'Emploi'}</span></div>
      <h3>${echap(o.titre)}</h3>
      <div class="offre-meta">${echap(o.entreprise)} · ${o.places} place(s) · ${exigenceLangue(o)}</div>
      <div class="poids-barre" title="Pondération des critères">${o.criteres.map(c =>
        `<i class="${stage && c.transversale ? 'retire' : ''}" style="width:${c.poids}%;background:${couleur(c.competence)}"></i>`).join('')}</div>
      <div class="legende">${o.criteres.map(c => `<span><i style="background:${couleur(c.competence)}"></i>${stage && c.transversale
        ? `<s>${echap(c.competence)} ${c.poids} %</s>` : `${echap(c.competence)} ${c.poids} %`}</span>`).join('')}</div>
      ${stage && o.criteres.some(c => c.transversale) ? '<div class="aide">Stage : les compétences transversales sont ignorées, les autres poids sont ramenés à 100 %.</div>' : ''}
      <div class="offre-meta">${o.bonus.length ? 'Bonus : ' + o.bonus.map(b => `<span class="mono">${echap(b.code)}</span> +${b.bonus}`).join(', ') : 'Aucun certificat valorisé'}</div>
      <div class="offre-actions">
        <button class="btn petit" data-classement="${o.id}">Voir le classement</button>
        <button class="lien" data-mod-offre="${o.id}">Modifier</button>
        <button class="lien danger" data-sup-offre="${o.id}">Supprimer</button>
      </div>
    </div>`;
}

function ligneCritere(competences, c = {}) {
    return `<div class="ligne-critere">
      <select name="competence" aria-label="Compétence">${competences.map(k => `<option value="${k.code}" ${k.code === c.competence ? 'selected' : ''}>${echap(k.code)} – ${echap(k.nom)}${k.transversale ? ' (transversale)' : ''}</option>`).join('')}</select>
      <input name="poids" type="number" min="1" max="100" value="${c.poids ?? ''}" aria-label="Poids en %" placeholder="Poids %">
      <button type="button" class="retirer" title="Retirer">×</button></div>`;
}

function ligneBonus(certs, b = {}) {
    return `<div class="ligne-bonus">
      <select name="certificatId" aria-label="Certificat">${certs.map(c => `<option value="${c.id}" ${c.id == b.certificatId ? 'selected' : ''}>${echap(c.code)} – ${echap(c.nom)}</option>`).join('')}</select>
      <input name="bonus" type="number" min="0" max="10" step="0.5" value="${b.bonus ?? 5}" aria-label="Bonus en points">
      <button type="button" class="retirer" title="Retirer">×</button></div>`;
}

function formulaireOffre(o, competences, certs) {
    const edition = !!o;
    o = o || { reference: '', titre: '', entreprise: '', type: 'STAGE', places: 1, langue: 'Anglais', niveauMin: 'B1',
               criteres: [{ competence: competences[0]?.code, poids: 100 }], bonus: [] };
    $('#modale-titre').textContent = edition ? `Modifier l'offre ${o.reference}` : 'Nouvelle offre';
    $('.modale-boite').classList.add('large');
    const form = $('#modale-form');
    form.id = 'modale-form';
    form.innerHTML = `
      <div id="offre-form" class="form-grille">
        <label>Référence<input name="reference" value="${echap(o.reference)}" placeholder="OFF-2027-040" pattern="OFF-[0-9]{4}-[0-9]{3}" required ${edition ? 'readonly' : ''}></label>
        <label>Type<select name="type"><option value="STAGE" ${o.type === 'STAGE' ? 'selected' : ''}>Stage</option><option value="EMPLOI" ${o.type === 'EMPLOI' ? 'selected' : ''}>Emploi</option></select></label>
        <label class="plein">Intitulé<input name="titre" value="${echap(o.titre)}" required></label>
        <label>Entreprise<input name="entreprise" value="${echap(o.entreprise)}" required></label>
        <label>Places<input name="places" type="number" min="1" value="${o.places}" required></label>
        <label>Langue exigée<input name="langue" value="${echap(o.langue || '')}" placeholder="(aucune)"></label>
        <label>Niveau minimal<select name="niveauMin"><option value="">—</option>${NIVEAUX.map(n => `<option ${n === o.niveauMin ? 'selected' : ''}>${n}</option>`).join('')}</select></label>
      </div>
      <div class="section-form">
        <h4>Critères <span id="total-poids" class="total">0 %</span></h4>
        <div id="criteres">${o.criteres.map(c => ligneCritere(competences, c)).join('')}</div>
        <button type="button" class="lien" id="ajouter-critere">+ Ajouter un critère</button>
        <p class="aide">Pour un stage, les compétences transversales (Anglais) sont ignorées par le service Calcul.</p>
      </div>
      <div class="section-form">
        <h4>Certificats valorisés <span class="muted" style="font-weight:400;font-size:12px">bonus de 0 à 10 points</span></h4>
        <div id="bonus">${o.bonus.map(b => ligneBonus(certs, b)).join('')}</div>
        <button type="button" class="lien" id="ajouter-bonus">+ Ajouter un certificat</button>
      </div>
      <div class="actions"><button type="button" class="btn secondaire" id="annuler">Annuler</button>
        <button type="submit" class="btn" id="offre-enregistrer">Enregistrer</button></div>`;
    $('#modale').classList.remove('cache');

    const majTotal = () => {
        const total = [...form.querySelectorAll('#criteres input[name=poids]')].reduce((s, i) => s + (Number(i.value) || 0), 0);
        const t = $('#total-poids');
        t.textContent = `Total : ${total} % / 100 %`;
        t.className = 'total ' + (total === 100 ? 'ok' : 'ko');
        $('#offre-enregistrer').disabled = total !== 100;
    };
    const brancher = () => {
        form.querySelectorAll('.retirer').forEach(b => b.onclick = () => { b.parentElement.remove(); majTotal(); });
        form.querySelectorAll('#criteres input').forEach(i => i.oninput = majTotal);
    };
    $('#ajouter-critere').onclick = () => { $('#criteres').insertAdjacentHTML('beforeend', ligneCritere(competences)); brancher(); majTotal(); };
    $('#ajouter-bonus').onclick = () => { $('#bonus').insertAdjacentHTML('beforeend', ligneBonus(certs)); brancher(); };
    $('#annuler').onclick = fermerOffre;
    brancher();
    majTotal();

    form.onsubmit = async (ev) => {
        ev.preventDefault();
        const f = Object.fromEntries(new FormData(form).entries());
        const corps = {
            reference: f.reference.trim().toUpperCase(), titre: f.titre, entreprise: f.entreprise, type: f.type,
            places: Number(f.places), langue: f.langue.trim() || null, niveauMin: f.niveauMin || null,
            criteres: [...form.querySelectorAll('.ligne-critere')].map(l => ({
                competence: l.querySelector('select').value, poids: Number(l.querySelector('input').value) })),
            bonus: [...form.querySelectorAll('.ligne-bonus')].map(l => ({
                certificatId: Number(l.querySelector('select').value), bonus: Number(l.querySelector('input').value) }))
        };
        try {
            if (edition) await API.modifierOffre(o.id, corps); else await API.creerOffre(corps);
            succes(edition ? 'Offre modifiée.' : 'Offre créée (HTTP 201).');
            fermerOffre();
            VUES.offres();
        } catch (e) {
            erreur(e); // le formulaire reste ouvert
        }
    };
}

function fermerOffre() {
    $('.modale-boite').classList.remove('large');
    fermerModale();
}

// ------------------------------------------------------------------ détail du score et espace étudiant
function detailScore(l, type) {
    const stage = type === 'STAGE';
    return `
      <div class="sur-titre">Détail du score · ${echap(l.prenom)} ${echap(l.nom)}</div>
      ${l.elimine ? `<div class="encart ko"><b>Éliminé :</b> ${echap(l.motif)}. Le seuil de langue est éliminatoire, le score vaut 0.</div>` : ''}
      ${l.incomplet ? '<div class="encart wa">Au moins une compétence demandée n\'a pas de note : elle compte pour 0.</div>' : ''}
      <div class="score-grand">${pct(l.score)}<small> / 100</small></div>
      <div class="formule">base ${pct(l.base)} + bonus ${pct(l.bonus)}${l.score >= 100 ? ' (plafonné à 100)' : ''}</div>
      <table class="detail-table">
        <thead><tr><th>Compétence</th><th class="droite">Poids</th><th class="droite">Effectif</th><th class="droite">Étudiant</th><th class="droite">Points</th></tr></thead>
        <tbody>${l.details.map(d => `<tr class="${d.retire ? 'retire' : ''}">
          <td><span class="pastille" style="background:${couleur(d.competence)};margin-right:6px"></span><span class="nom-critere">${echap(d.competence)}</span>
            ${d.retire ? '<div class="note-retrait">ignoré : stage, compétence transversale</div>' : ''}</td>
          <td class="droite num">${d.poids} %</td><td class="droite num">${d.retire ? '—' : pct(d.poidsEffectif) + ' %'}</td>
          <td class="droite num">${d.pourcentage == null ? 'n. é.' : pct(d.pourcentage) + ' %'}</td>
          <td class="droite num">${pct(d.contribution)}</td></tr>`).join('')}
        </tbody>
      </table>
      <p class="aide">${stage ? 'Règle stage : les matières transversales ne comptent pas, les poids restants sont ramenés à 100 %.'
                              : 'Règle emploi : toutes les compétences comptent, les certificats valorisés ajoutent un bonus.'}</p>`;
}

function carteMesOffres(o) {
    const etat = o.elimine ? ['elimine', 'Éliminé · ' + o.motif] : o.compatible ? ['compatible', 'Compatible'] : ['faible', 'Score < 50'];
    const c = o.elimine ? 'var(--ko)' : couleurScore(o.score);
    return `<div class="mes-offre">
      <div class="anneau" style="background:conic-gradient(${c} ${o.score * 3.6}deg, #edf1f7 0)"><span>${o.elimine ? '—' : Math.round(o.score)}</span></div>
      <div><h4>${echap(o.titre)}</h4><p>${echap(o.entreprise)} · <span class="type ${o.type}">${o.type === 'STAGE' ? 'Stage' : 'Emploi'}</span>
        <span class="mono">${echap(o.reference)}</span>${o.incomplet ? ' · <span style="color:var(--wa)">notes incomplètes</span>' : ''}</p></div>
      <span class="etat-offre ${etat[0]}">${echap(etat[1])}</span></div>`;
}
