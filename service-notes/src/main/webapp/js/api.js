/*
 * Couche d'accès aux services (côté navigateur).
 * - Service Notes (REST/JSON)   : URL relative "api/..." (même application web)
 * - Service Relevés (REST/XML)  : "/notafss-releves/api/..." (même Tomcat)
 * Le service Calcul (SOAP) n'est jamais appelé directement : c'est le service Notes qui le consomme.
 */
const API = {
    baseNotes: 'api',
    baseReleves: '/notafss-releves/api',

    /** Appel HTTP générique : renvoie le JSON, ou lève une erreur {status, message}. */
    async requete(url, methode = 'GET', corps = null, type = 'json') {
        const options = { method: methode, headers: { 'Accept': type === 'xml' ? 'application/xml' : 'application/json' } };
        if (corps !== null) {
            options.headers['Content-Type'] = 'application/json';
            options.body = JSON.stringify(corps);
        }
        let reponse;
        try {
            reponse = await fetch(url, options);
        } catch (e) {
            throw { status: 0, message: 'Serveur injoignable : Tomcat est-il démarré ?' };
        }
        if (reponse.status === 204) return null;
        const texte = await reponse.text();
        if (!reponse.ok) {
            let message = texte;
            try { message = JSON.parse(texte).message || texte; } catch (e) { /* corps non JSON */ }
            throw { status: reponse.status, message: message || reponse.statusText };
        }
        if (type === 'xml') return texte;
        return texte ? JSON.parse(texte) : null;
    },

    // ----- Étudiants -----
    etudiants: (q) => API.requete(`${API.baseNotes}/etudiants${q ? '?q=' + encodeURIComponent(q) : ''}`),
    creerEtudiant: (e) => API.requete(`${API.baseNotes}/etudiants`, 'POST', e),
    modifierEtudiant: (id, e) => API.requete(`${API.baseNotes}/etudiants/${id}`, 'PUT', e),
    supprimerEtudiant: (id) => API.requete(`${API.baseNotes}/etudiants/${id}`, 'DELETE'),
    resultat: (id) => API.requete(`${API.baseNotes}/etudiants/${id}/resultat`),

    // ----- Matières -----
    matieres: () => API.requete(`${API.baseNotes}/matieres`),
    creerMatiere: (m) => API.requete(`${API.baseNotes}/matieres`, 'POST', m),
    modifierMatiere: (id, m) => API.requete(`${API.baseNotes}/matieres/${id}`, 'PUT', m),
    supprimerMatiere: (id) => API.requete(`${API.baseNotes}/matieres/${id}`, 'DELETE'),

    // ----- Notes -----
    notes: (etudiantId) => API.requete(`${API.baseNotes}/notes${etudiantId ? '?etudiantId=' + etudiantId : ''}`),
    creerNote: (n) => API.requete(`${API.baseNotes}/notes`, 'POST', n),
    modifierNote: (id, n) => API.requete(`${API.baseNotes}/notes/${id}`, 'PUT', n),
    supprimerNote: (id) => API.requete(`${API.baseNotes}/notes/${id}`, 'DELETE'),

    // ----- Relevés (XML) -----
    releveXml: (id) => API.requete(`${API.baseReleves}/releves/${id}`, 'GET', null, 'xml'),
    xpath: (id, expr) => API.requete(`${API.baseReleves}/releves/${id}/xpath?expr=${encodeURIComponent(expr)}`),
    requetesXpath: (id) => API.requete(`${API.baseReleves}/releves/${id}/requetes`),

    // ----- Employabilité : compétences, langues, certificats -----
    competences: () => API.requete(`${API.baseNotes}/competences`),
    profil: (id) => API.requete(`${API.baseNotes}/etudiants/${id}/competences`),
    ajouterLangue: (id, l) => API.requete(`${API.baseNotes}/etudiants/${id}/langues`, 'POST', l),
    supprimerLangue: (id, langue) => API.requete(`${API.baseNotes}/etudiants/${id}/langues/${encodeURIComponent(langue)}`, 'DELETE'),
    certificats: () => API.requete(`${API.baseNotes}/certificats`),
    ajouterCertificat: (id, c) => API.requete(`${API.baseNotes}/etudiants/${id}/certificats`, 'POST', c),
    supprimerCertificat: (id, certId) => API.requete(`${API.baseNotes}/etudiants/${id}/certificats/${certId}`, 'DELETE'),

    // ----- Employabilité : offres et classement (le score vient du service SOAP) -----
    offres: () => API.requete(`${API.baseNotes}/offres`),
    offre: (id) => API.requete(`${API.baseNotes}/offres/${id}`),
    creerOffre: (o) => API.requete(`${API.baseNotes}/offres`, 'POST', o),
    modifierOffre: (id, o) => API.requete(`${API.baseNotes}/offres/${id}`, 'PUT', o),
    supprimerOffre: (id) => API.requete(`${API.baseNotes}/offres/${id}`, 'DELETE'),
    classement: (id) => API.requete(`${API.baseNotes}/offres/${id}/classement`),
    offresEtudiant: (id) => API.requete(`${API.baseNotes}/etudiants/${id}/offres`),

    // ----- CV XML (service Relevés) -----
    cv: (id) => API.requete(`${API.baseReleves}/cv/${id}`, 'GET', null, 'xml')
};
