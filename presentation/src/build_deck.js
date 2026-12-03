/*
 * NotaFSS — présentation du mini-projet (PptxGenJS, skill create-deck), identité « Campus clair ».
 * node build_deck.js  →  ../NotaFSS_Presentation.pptx
 * Récit : des notes aux compétences, des compétences à l'embauche.
 */
const pptxgen = require("pptxgenjs");
const sizes = require("./img/sizes.json");

// ── BRAND : bandeau bleu nuit (faculté), contenu clair, couleurs des services (identiques à l'IHM) ──
const B = {
  bg: "F3F6FB", surface: "FFFFFF", surface2: "EEF2F8", border: "DCE3EF",
  text: "0F1830", muted: "5F6B86", dim: "8A94AB", navy: "0F1830", navy2: "1B2748", navyLine: "33406A", onNavy: "AAB6D3",
  rest: "0F9F6E", soap: "7C3AED", xml: "0891B2", gold: "D97706", red: "DC2626", ihm: "0284C7", pink: "DB2777", blue: "2563EB",
  okBg: "E3F5EC", waBg: "FDF1DC", koBg: "FDEAEA", vioBg: "F1EBFF", cyBg: "E0F5FA",
};
const CLAIR = { "2563EB": "93C5FD", D97706: "FBBF24", "0891B2": "67E8F9", "7C3AED": "C4B5FD", "0F9F6E": "6EE7B7", DB2777: "F9A8D4" };
const F = "Calibri", M = "Consolas";
const YASSINE = { nom: "Yassine", c: B.soap }, AHMED = { nom: "Ahmed", c: B.rest };
const COMP = { JAVA: "0F9F6E", XML: "06B6D4", BD: "F59E0B", RES: "3B82F6", GL: "8B5CF6", C: "DB2777", ANG: "64748B" };

const pres = new pptxgen();
pres.layout = "LAYOUT_WIDE"; // 13.333 x 7.5 in
pres.title = "NotaFSS – Notes et employabilité";
pres.author = "Mohamed Yassine Essafi & Ahmed Salah";

const SECTIONS = [
  { n: "01", t: "Sujet et architecture", s: "Le retour de l'enseignante, notre réponse, 3 services", c: B.blue, slide: 3 },
  { n: "02", t: "Employabilité", s: "Compétences, offres, règles du score, classement", c: B.gold, slide: 7 },
  { n: "03", t: "Technologies XML", s: "Relevé et CV : XSD, JAXB, XPath", c: B.xml, slide: 10 },
  { n: "04", t: "SOAP · Jakarta & JAXB", s: "calculerScore : cycle de vie complet", c: B.soap, slide: 12 },
  { n: "05", t: "REST et base de données", s: "Ressources, codes HTTP, CRUD, cohérence", c: B.rest, slide: 16 },
  { n: "06", t: "IHM, démo et bilan", s: "Interface « Campus clair », applications réparties", c: B.pink, slide: 18 },
];
let page = 0;

// ── HELPERS ──────────────────────────────────────────────────────────────
function base(notes, fond = B.bg) {
  const s = pres.addSlide();
  s.background = { color: fond };
  page++;
  s.addNotes(notes);
  return s;
}
function txt(s, text, x, y, w, h, o = {}) {
  s.addText(text, Object.assign({ x, y, w, h, fontFace: F, fontSize: 14, color: B.text, margin: 0, valign: "top" }, o));
}
function card(s, x, y, w, h, o = {}) {
  s.addShape(pres.shapes.ROUNDED_RECTANGLE, { x, y, w, h, rectRadius: o.r ?? 0.08,
    fill: { color: o.fill || B.surface }, line: { color: o.line || B.border, width: o.lw || 1 } });
  if (o.accent) s.addShape(pres.shapes.RECTANGLE, { x, y: y + 0.12, w: 0.06, h: h - 0.24, fill: { color: o.accent }, line: { type: "none" } });
}
function code(s, key, x, y, maxW, maxH, align = "left") {
  const [pw, ph] = sizes[key];
  let w = maxW, h = (ph / pw) * w;
  if (h > maxH) { h = maxH; w = (pw / ph) * h; }
  const dx = align === "center" ? (maxW - w) / 2 : align === "right" ? maxW - w : 0;
  s.addImage({ path: `img/${key}.png`, x: x + dx, y, w, h });
  return { x: x + dx, y, w, h };
}
const reels = require("./img/reel/sizes.json");
function reel(s, key, x, y, maxW, maxH, align = "left") {
  const [pw, ph] = reels[key];
  let w = maxW, h = (ph / pw) * w;
  if (h > maxH) { h = maxH; w = (pw / ph) * h; }
  const dx = align === "center" ? (maxW - w) / 2 : align === "right" ? maxW - w : 0;
  s.addShape(pres.shapes.RECTANGLE, { x: x + dx - 0.02, y: y - 0.02, w: w + 0.04, h: h + 0.04, fill: { color: B.border }, line: { type: "none" } });
  s.addImage({ path: `img/reel/${key}.png`, x: x + dx, y, w, h });
  const ty = h < 1.2 ? y + h + 0.06 : y + h - 0.32;   // capture basse : badge sous l'image, pour ne rien cacher
  s.addShape(pres.shapes.ROUNDED_RECTANGLE, { x: x + dx + w - 1.38, y: ty, w: 1.3, h: 0.26, rectRadius: 0.13, fill: { color: B.rest }, line: { color: B.rest } });
  txt(s, "✓ capture réelle", x + dx + w - 1.38, ty, 1.3, 0.26, { fontSize: 9.5, bold: true, color: "FFFFFF", align: "center", valign: "middle" });
  return { x: x + dx, y, w, h };
}
function capture(s, nom, x, y, w) {
  const h = w * 1800 / 2880;
  s.addShape(pres.shapes.RECTANGLE, { x: x - 0.02, y: y - 0.02, w: w + 0.04, h: h + 0.04, fill: { color: B.border }, line: { type: "none" } });
  s.addImage({ path: `../../docs/img/${nom}.png`, x, y, w, h });
  return h;
}
function arrow(s, x1, y1, x2, y2, color, o = {}) {
  s.addShape(pres.shapes.LINE, { x: Math.min(x1, x2), y: Math.min(y1, y2), w: Math.abs(x2 - x1) || 0.001, h: Math.abs(y2 - y1) || 0.001,
    flipH: x2 < x1, flipV: y2 < y1, line: { color, width: o.w || 2, endArrowType: o.noHead ? undefined : "triangle",
      beginArrowType: o.both ? "triangle" : undefined, dashType: o.dash ? "dash" : "solid" } });
}
function badge(s, n, x, y, c, d = 0.4) {
  s.addShape(pres.shapes.OVAL, { x, y, w: d, h: d, fill: { color: c }, line: { color: c } });
  txt(s, String(n), x, y, d, d, { fontSize: 13, bold: true, color: "FFFFFF", align: "center", valign: "middle" });
}
function pill(s, t, x, y, w, c, o = {}) {
  s.addShape(pres.shapes.ROUNDED_RECTANGLE, { x, y, w, h: o.h || 0.34, rectRadius: 0.17, fill: { color: o.fill || B.surface }, line: { color: c, width: 1.25 } });
  txt(s, t, x, y, w, o.h || 0.34, { fontSize: o.fs || 11, bold: true, color: o.tc || c, align: "center", valign: "middle", fontFace: o.mono ? M : F, hyperlink: o.link });
}
function table(s, rows, x, y, colW, o = {}) {
  const head = rows[0].map(t => ({ text: t, options: { bold: true, color: "FFFFFF", fill: { color: o.head || B.navy }, fontFace: F, fontSize: o.fs || 12.5 } }));
  const body = rows.slice(1).map((r, i) => r.map((cell, j) => {
    const c = typeof cell === "object" ? cell : { text: cell };
    return { text: c.text, options: Object.assign({
      color: j === 0 ? (o.c0 || B.text) : B.text, bold: j === 0 && !!o.b0, fontFace: (o.monoCols || []).includes(j) ? M : F,
      fontSize: o.fs || 12.5, fill: { color: i % 2 ? B.surface2 : B.surface } }, c.options || {}) };
  }));
  s.addTable([head, ...body], { x, y, w: colW.reduce((a, b) => a + b, 0), colW, border: { type: "solid", pt: 0.75, color: B.border },
    margin: [4, 7, 4, 7], valign: "middle", rowH: o.rowH || 0.4 });
}
function header(s, sec, title, sub, orateur) {
  const S = SECTIONS[sec];
  s.addShape(pres.shapes.RECTANGLE, { x: 0, y: 0, w: 13.333, h: 1.82, fill: { color: B.navy }, line: { type: "none" } });
  s.addShape(pres.shapes.RECTANGLE, { x: 0, y: 1.82, w: 13.333, h: 0.05, fill: { color: S.c }, line: { type: "none" } });
  txt(s, `${S.n}  ·  ${S.t.toUpperCase()}`, 0.55, 0.32, 6.2, 0.32, { fontSize: 11, bold: true, color: CLAIR[S.c], charSpacing: 3 });
  txt(s, title, 0.55, 0.66, 12.2, 0.65, { fontSize: 27, bold: true, color: "FFFFFF", valign: "middle" });
  if (sub) txt(s, sub, 0.55, 1.3, 12.2, 0.36, { fontSize: 13, color: B.onNavy, valign: "middle" });
  if (orateur) {
    s.addShape(pres.shapes.ROUNDED_RECTANGLE, { x: 6.75, y: 0.29, w: 1.15, h: 0.34, rectRadius: 0.17, fill: { color: orateur.c }, line: { color: orateur.c } });
    txt(s, "🎤 " + orateur.nom, 6.75, 0.29, 1.15, 0.34, { fontSize: 10.5, bold: true, color: "FFFFFF", align: "center", valign: "middle" });
  }
  s.addShape(pres.shapes.ROUNDED_RECTANGLE, { x: 8.05, y: 0.29, w: 1.15, h: 0.34, rectRadius: 0.17, fill: { color: B.navy2 }, line: { color: B.navyLine } });
  txt(s, "≡ Sommaire", 8.05, 0.29, 1.15, 0.34, { fontSize: 10.5, color: B.onNavy, align: "center", valign: "middle", hyperlink: { slide: 2, tooltip: "Retour au sommaire" } });
  SECTIONS.forEach((x, i) => {
    const px = 9.32 + i * 0.58, on = i === sec;
    s.addShape(pres.shapes.ROUNDED_RECTANGLE, { x: px, y: 0.29, w: 0.5, h: 0.34, rectRadius: 0.08, fill: { color: on ? x.c : B.navy2 }, line: { color: on ? x.c : B.navyLine } });
    txt(s, x.n, px, 0.29, 0.5, 0.34, { fontFace: M, fontSize: 10.5, bold: true, color: on ? "FFFFFF" : B.onNavy, align: "center", valign: "middle", hyperlink: { slide: x.slide, tooltip: x.t } });
  });
  txt(s, "NotaFSS · Notes et employabilité · LSI3 FSS", 0.55, 7.1, 6, 0.26, { fontSize: 9.5, color: B.dim, valign: "middle" });
  txt(s, String(page).padStart(2, "0"), 12.1, 7.1, 0.7, 0.26, { fontFace: M, fontSize: 10, color: B.dim, align: "right", valign: "middle" });
}
function svcBox(s, x, y, w, h, titre, techno, c, details) {
  card(s, x, y, w, h, { line: c, lw: 1.5 });
  s.addShape(pres.shapes.RECTANGLE, { x, y, w, h: 0.42, fill: { color: c }, line: { color: c } });
  txt(s, titre, x, y, w, 0.42, { fontSize: 14, bold: true, color: "FFFFFF", align: "center", valign: "middle" });
  txt(s, techno, x + 0.15, y + 0.5, w - 0.3, 0.3, { fontSize: 11.5, bold: true, color: c });
  if (details) txt(s, details, x + 0.15, y + 0.82, w - 0.3, h - 0.9, { fontSize: 10.5, color: B.muted });
}
function puces(s, items, x, y, w, h, o = {}) {
  txt(s, items.map((t, i) => ({ text: t, options: { bullet: true, breakLine: i < items.length - 1 } })), x, y, w, h,
    Object.assign({ fontSize: 12.5, paraSpaceAfter: 6 }, o));
}

// ═════════════════════════ 1. TITRE ═════════════════════════
{
  const s = base(`[Yassine · 30 s] Bonjour. Nous sommes Mohamed Yassine Essafi et Ahmed Salah, et nous vous présentons NotaFSS.
NotaFSS part des notes des étudiants et les transforme en employabilité. Les notes donnent un profil de compétences en pourcentage. On y ajoute les langues et les certificats. Une entreprise ou la faculté peut alors publier une offre de stage ou d'emploi et obtenir un classement des étudiants.
Le tout est construit en architecture orientée services : un service SOAP pour les calculs officiels, un service REST avec MySQL pour les données, et un service XML pour le relevé et le CV. Je présenterai la partie XML et SOAP, Ahmed la partie REST, base de données et interface.`, B.navy);
  s.addShape(pres.shapes.OVAL, { x: 8.9, y: -2.4, w: 7.0, h: 7.0, fill: { color: B.navy2 }, line: { type: "none" } });
  s.addShape(pres.shapes.RECTANGLE, { x: 0, y: 7.38, w: 13.333, h: 0.12, fill: { color: B.rest }, line: { type: "none" } });
  txt(s, "FACULTÉ DES SCIENCES DE SFAX  ·  LSI3  ·  2026-2027", 0.65, 0.6, 8, 0.35, { fontSize: 12, bold: true, color: "6EE7B7", charSpacing: 3 });
  txt(s, "Mini-projet · Architecture SOA et services web", 0.65, 1.3, 8, 0.45, { fontSize: 17, color: B.onNavy });
  txt(s, [{ text: "Nota", options: { color: "FFFFFF" } }, { text: "FSS", options: { color: "6EE7B7" } }], 0.65, 1.8, 7, 1.25, { fontSize: 72, bold: true, valign: "middle" });
  txt(s, "Des notes aux compétences,\ndes compétences à l'embauche.", 0.65, 3.05, 7.1, 0.85, { fontSize: 21, bold: true, color: "FFFFFF" });
  txt(s, "Profil de compétences calculé à partir des notes, langues et certificats, offres de stage et d'emploi, classement des candidats : en XML, SOAP et REST.",
    0.65, 3.95, 6.9, 0.7, { fontSize: 13.5, color: B.onNavy });
  [["XML · XSD · XPath", "67E8F9"], ["SOAP · JAXB", "C4B5FD"], ["REST · MySQL", "6EE7B7"], ["IHM web", "93C5FD"]].forEach(([t, c], i) =>
    pill(s, t, 0.65 + i * 1.72, 4.8, 1.6, c, { h: 0.42, fs: 11.5, fill: B.navy2 }));
  s.addShape(pres.shapes.ROUNDED_RECTANGLE, { x: 0.65, y: 5.45, w: 6.6, h: 1.1, rectRadius: 0.08, fill: { color: B.navy2 }, line: { color: B.navyLine } });
  txt(s, [{ text: "Mohamed Yassine Essafi", options: { bold: true, color: "C4B5FD", breakLine: true } }, { text: "SOAP · JAXB · XML", options: { color: B.onNavy } }], 0.9, 5.58, 3.0, 0.9, { fontSize: 14 });
  txt(s, [{ text: "Ahmed Salah", options: { bold: true, color: "6EE7B7", breakLine: true } }, { text: "REST · BD · IHM", options: { color: B.onNavy } }], 4.2, 5.58, 3.0, 0.9, { fontSize: 14 });
  txt(s, "Enseignants : C. A. Zayani · H. Hakim · N. Benhmed", 0.65, 6.8, 8, 0.3, { fontSize: 11.5, color: B.dim });
  // aperçu de l'IHM
  s.addShape(pres.shapes.RECTANGLE, { x: 7.95, y: 1.55, w: 4.95, h: 3.1, fill: { color: "FFFFFF" }, line: { color: B.navyLine, width: 1 } });
  s.addImage({ path: "../../docs/img/ihm2_classement.png", x: 8.0, y: 1.6, w: 4.85, h: 3.03 });
  txt(s, "Classement d'une offre de stage · score calculé par le service SOAP", 7.95, 4.75, 4.95, 0.3, { fontSize: 10.5, color: B.onNavy, italic: true });
}

// ═════════════════════════ 2. SOMMAIRE ═════════════════════════
{
  const s = base(`[Ahmed · 20 s] Notre présentation suit six parties. D'abord le sujet, avec le retour de notre enseignante et notre réponse, puis l'architecture. Ensuite le cœur du projet : l'employabilité, avec les règles du score. Puis les trois technologies du cours appliquées à cette fonctionnalité : XML, SOAP et REST avec la base de données. Enfin l'interface, la démo et le bilan.
(En mode diaporama, chaque carte est cliquable, et les pastilles 01 à 06 en haut des slides permettent de revenir sur une partie pendant les questions.)`);
  s.addShape(pres.shapes.RECTANGLE, { x: 0, y: 0, w: 13.333, h: 1.82, fill: { color: B.navy }, line: { type: "none" } });
  txt(s, "SOMMAIRE", 0.55, 0.42, 5, 0.35, { fontSize: 12, bold: true, color: "6EE7B7", charSpacing: 4 });
  txt(s, "Plan de la présentation", 0.55, 0.8, 9, 0.65, { fontSize: 30, bold: true, color: "FFFFFF" });
  txt(s, "Cliquez sur une partie pour y accéder", 0.55, 1.36, 9, 0.32, { fontSize: 12.5, color: B.onNavy, italic: true });
  SECTIONS.forEach((S, i) => {
    const col = i % 3, row = Math.floor(i / 3), x = 0.55 + col * 4.12, y = 2.2 + row * 2.4;
    card(s, x, y, 3.9, 2.15);
    s.addShape(pres.shapes.RECTANGLE, { x, y, w: 3.9, h: 0.08, fill: { color: S.c }, line: { type: "none" } });
    txt(s, S.n, x + 0.28, y + 0.28, 1.2, 0.65, { fontFace: M, fontSize: 32, bold: true, color: S.c });
    txt(s, S.t, x + 0.28, y + 0.98, 3.4, 0.42, { fontSize: 18, bold: true });
    txt(s, S.s, x + 0.28, y + 1.42, 3.4, 0.55, { fontSize: 12.5, color: B.muted });
    txt(s, `→ ${S.slide}`, x + 3.1, y + 0.3, 0.6, 0.35, { fontSize: 11, color: S.c, align: "right" });
    if (i === 1) pill(s, "NOUVEAU", x + 1.55, y + 0.4, 1.2, B.gold, { h: 0.3, fs: 9.5, fill: B.waBg });
    txt(s, "", x, y, 3.9, 2.15, { hyperlink: { slide: S.slide, tooltip: "Aller à : " + S.t } });
  });
}

// ═════════════════════════ 3. LE PROBLÈME ═════════════════════════
{
  const s = base(`[Ahmed · 50 s] Le problème. Aujourd'hui, les notes sont dispersées dans des tableurs, chaque département recalcule les moyennes à sa manière, et le relevé est un PDF qu'on ne peut pas vérifier automatiquement.
Mais surtout, les notes ne servent à rien pour l'embauche. Une entreprise qui cherche un stagiaire Java ne sait pas quels étudiants sont forts en Java : elle reçoit des relevés et compare à la main.
NotaFSS répond aux quatre problèmes : une API REST avec MySQL pour centraliser, un service SOAP officiel pour calculer, un relevé et un CV en XML vérifiables, et un profil de compétences avec un classement des candidats par offre.`);
  header(s, 0, "Le problème et notre réponse", "Un cas réel : de la saisie des notes jusqu'au choix d'un stagiaire", AHMED);
  const pb = [["Saisie dispersée", "tableurs différents par enseignant"], ["Calculs différents", "chaque département a sa formule"],
    ["Documents non exploitables", "un PDF ne se vérifie pas automatiquement"], ["Notes inutiles pour l'embauche", "l'entreprise compare des relevés à la main"]];
  const sol = [["API REST + MySQL", "données centralisées, contraintes, CRUD", B.rest], ["Service SOAP officiel", "un seul calcul : moyenne ET score d'un candidat", B.soap],
    ["Relevé et CV en XML + XSD", "documents vérifiables, interrogeables en XPath", B.xml], ["Compétences + classement", "% Java, XML, C… · langues · certificats · offres", B.gold]];
  txt(s, "Aujourd'hui", 0.55, 2.05, 5, 0.35, { fontSize: 15, bold: true, color: B.red });
  txt(s, "Avec NotaFSS", 6.95, 2.05, 5, 0.35, { fontSize: 15, bold: true, color: B.rest });
  pb.forEach(([t, d], i) => {
    const y = 2.5 + i * 1.05, last = i === 3;
    card(s, 0.55, y, 5.6, 0.88, { accent: B.red, fill: last ? B.koBg : B.surface });
    txt(s, t, 0.85, y + 0.1, 5, 0.35, { fontSize: 15, bold: true });
    txt(s, d, 0.85, y + 0.47, 5, 0.32, { fontSize: 12, color: B.muted });
    arrow(s, 6.25, y + 0.44, 6.85, y + 0.44, B.dim);
    const [t2, d2, c2] = sol[i];
    card(s, 6.95, y, 5.85, 0.88, { accent: c2, fill: last ? B.waBg : B.surface });
    txt(s, t2, 7.25, y + 0.1, 5.4, 0.35, { fontSize: 15, bold: true, color: c2 });
    txt(s, d2, 7.25, y + 0.47, 5.4, 0.32, { fontSize: 12, color: B.muted });
  });
  txt(s, "Utilisateurs : enseignants (saisie) · scolarité (relevés) · étudiants (profil, offres, CV) · entreprises et faculté (offres, classement)",
    0.55, 6.72, 12.25, 0.32, { fontSize: 12, color: B.muted, italic: true });
}

// ═════════════════════════ 4. LE RETOUR DE L'ENSEIGNANTE ═════════════════════════
{
  const s = base(`[Yassine · 1 min] Avant cette présentation, nous avons montré notre idée à notre enseignante. Son avis : le projet était un peu simple et limité, puisqu'il s'arrêtait au calcul des moyennes. Elle nous a proposé d'aller vers l'employabilité, avec trois pistes.
Premièrement, des critères de CV en pourcentage : par exemple Java, C, XML. Nous les calculons à partir des notes : chaque matière alimente une compétence, et le pourcentage est la moyenne pondérée des notes ramenée sur 100.
Deuxièmement, les compétences utiles à l'embauche : les certificats et les langues. Nous les enregistrons pour chaque étudiant, avec les niveaux du Cadre européen, de A1 à C2.
Troisièmement, le choix de stage : par exemple, un stage ne demande pas les notes des matières transversales. Nous en avons fait une règle du score : pour un stage, les compétences transversales comme l'Anglais sont retirées ; pour un emploi, tout compte.
Et chaque piste utilise une technologie du cours : REST et MySQL pour les données, SOAP pour le score officiel, XML pour le CV.`);
  header(s, 0, "Ce que l'enseignante nous a demandé, et notre réponse", "« Un peu simple et limité » → passer de la gestion des notes à l'employabilité", YASSINE);
  const lignes = [
    ["Critères de CV en %", "Java, C, XML…", "Profil de compétences calculé à partir des notes (matière → compétence)", "REST + MySQL", B.rest],
    ["Compétences pour l'embauche", "certificats, langues", "Langues au niveau CECRL (A1 à C2) et certificats de chaque étudiant", "REST + XML (CV)", B.xml],
    ["Choix de stage", "ex. : pas de notes transversales", "Règle du score : stage = transversales retirées ; emploi = tout compte, bonus des certificats", "SOAP calculerScore", B.soap],
  ];
  txt(s, "Sa proposition", 0.55, 2.05, 4, 0.35, { fontSize: 14, bold: true, color: B.gold });
  txt(s, "Notre réponse dans NotaFSS", 5.25, 2.05, 6, 0.35, { fontSize: 14, bold: true, color: B.rest });
  lignes.forEach(([t, d, r, tech, c], i) => {
    const y = 2.5 + i * 1.32;
    card(s, 0.55, y, 4.2, 1.15, { fill: B.waBg, line: "F4D9A8" });
    badge(s, i + 1, 0.75, y + 0.36, B.gold, 0.42);
    txt(s, t, 1.35, y + 0.2, 3.3, 0.4, { fontSize: 15, bold: true });
    txt(s, d, 1.35, y + 0.62, 3.3, 0.35, { fontSize: 12.5, color: B.muted, italic: true });
    arrow(s, 4.82, y + 0.57, 5.2, y + 0.57, B.dim);
    card(s, 5.25, y, 7.55, 1.15, { accent: c });
    txt(s, r, 5.55, y + 0.16, 5.3, 0.85, { fontSize: 13.5, valign: "middle" });
    pill(s, tech, 10.85, y + 0.4, 1.8, c, { h: 0.36, fs: 10.5 });
  });
  card(s, 0.55, 6.47, 12.25, 0.5, { fill: B.surface2 });
  txt(s, "Deux publics : l'entreprise ou la faculté publie une offre et obtient un classement · l'étudiant voit son profil, ses offres compatibles et son CV XML",
    0.8, 6.47, 11.9, 0.5, { fontSize: 12.5, valign: "middle", color: B.text });
}

// ═════════════════════════ 5. ARCHITECTURE ═════════════════════════
{
  const s = base(`[Ahmed · 1 min] Voici l'architecture. Nous avons gardé trois services indépendants, et l'employabilité s'ajoute dans chacun, selon sa responsabilité.
Le service Notes, au centre, est un service REST dans Tomcat. Il gère maintenant aussi les compétences, les langues, les certificats et les offres dans MySQL, et c'est lui qui produit le classement.
Mais il ne calcule jamais un score lui-même : pour chaque étudiant, il appelle l'opération SOAP calculerScore du service Calcul, à travers le proxy généré par wsimport. Un seul endroit calcule, donc un seul résultat officiel.
Le service Relevés produit le relevé et maintenant le CV en XML. Il ne lit toujours pas la base : il demande le profil au service Notes en REST. Les services restent faiblement couplés.`);
  header(s, 0, "Architecture : trois services, l'employabilité dans chacun", "Chaque flèche est un appel réseau standard · un seul service calcule les scores", AHMED);
  card(s, 4.65, 2.1, 4.0, 0.72, { line: B.ihm, lw: 1.5 });
  txt(s, "Navigateur · IHM « Campus clair »", 4.65, 2.1, 4.0, 0.72, { fontSize: 15, bold: true, color: B.ihm, align: "center", valign: "middle" });
  svcBox(s, 4.2, 3.4, 4.9, 1.85, "① Service Notes", "REST · JAX-RS/Jersey · JPA · Tomcat", B.rest,
    "/etudiants · /matieres · /notes · /etudiants/{id}/resultat\n+ /competences · /etudiants/{id}/langues · /certificats\n+ /offres · /offres/{id}/classement");
  svcBox(s, 9.75, 3.4, 3.05, 1.85, "② Service Calcul", "SOAP · Jakarta XML WS · JAXB", B.soap, "Endpoint.publish :8081\ncalculerMoyenne\n+ calculerScore");
  svcBox(s, 0.55, 3.4, 3.05, 1.85, "③ Service Relevés", "REST · JAXB · XSD · XPath", B.xml, "/api/releves/{id}\n+ /api/cv/{id}\n…/xpath?expr= · …/requetes");
  arrow(s, 6.65, 2.84, 6.65, 3.37, B.ihm, { both: true });
  txt(s, "HTTP · JSON", 6.75, 2.95, 1.6, 0.3, { fontSize: 11, color: B.ihm });
  arrow(s, 5.0, 2.84, 2.4, 3.37, B.ihm);
  txt(s, "HTTP · XML", 2.4, 2.92, 1.6, 0.3, { fontSize: 11, color: B.ihm });
  arrow(s, 9.12, 4.1, 9.72, 4.1, B.soap);
  arrow(s, 9.72, 4.5, 9.12, 4.5, B.soap, { dash: true });
  txt(s, "SOAP", 9.12, 3.75, 0.6, 0.3, { fontSize: 11, bold: true, color: B.soap, align: "center" });
  arrow(s, 3.62, 4.3, 4.18, 4.3, B.xml);
  txt(s, "REST", 3.62, 3.95, 0.56, 0.3, { fontSize: 11, bold: true, color: B.xml, align: "center" });
  card(s, 9.75, 5.45, 3.05, 0.55, { fill: B.vioBg, line: B.soap });
  txt(s, "proxy généré par wsimport", 9.75, 5.45, 3.05, 0.55, { fontSize: 11.5, color: B.soap, align: "center", valign: "middle" });
  arrow(s, 6.65, 5.27, 6.65, 5.72, B.rest);
  s.addShape(pres.shapes.CAN, { x: 5.75, y: 5.72, w: 1.8, h: 0.95, fill: { color: B.gold }, line: { color: B.gold } });
  txt(s, "MySQL\nnotafss", 5.75, 5.97, 1.8, 0.6, { fontSize: 12, bold: true, color: "FFFFFF", align: "center", valign: "middle" });
  txt(s, "JPA / Hibernate · 10 tables", 6.8, 5.32, 2.4, 0.3, { fontSize: 10.5, color: B.muted });
  card(s, 0.55, 5.45, 3.05, 1.45, { fill: B.surface2, accent: B.xml });
  txt(s, "Le service Relevés ne lit jamais la base : il demande le profil au service Notes.", 0.8, 5.5, 2.7, 1.35, { fontSize: 12, valign: "middle" });
  card(s, 9.75, 6.15, 3.05, 0.75, { fill: B.waBg, line: "F4D9A8" });
  txt(s, "Le score n'est calculé qu'à un seul endroit : le service SOAP.", 9.9, 6.15, 2.8, 0.75, { fontSize: 11.5, color: B.text, valign: "middle" });
}

// ═════════════════════════ 6. DÉCOUPAGE & COUCHES ═════════════════════════
{
  const s = base(`[Ahmed · 50 s] Pourquoi ce découpage ? Une technologie par besoin. Le score d'un candidat est un résultat officiel, comme la moyenne : il doit être identique pour tous les clients, avec des erreurs normalisées. C'est donc une nouvelle opération SOAP, avec un contrat WSDL. Les offres, les langues et les certificats sont des données courantes : REST et JSON suffisent. Le CV est un document échangé avec des entreprises : XML validé par un schéma.
Dans chaque service, nous gardons les couches du cours : modèle, métier, service, serveur, et DAO pour la base. Résultat : la nouvelle fonctionnalité s'est ajoutée sans modifier ce qui existait. Les 37 tests de départ sont toujours verts.`);
  header(s, 0, "Pourquoi ce découpage ? Une technologie par besoin", "Orientation service, séparation des couches, interopérabilité", AHMED);
  table(s, [
    ["Besoin", "Service", "Choix", "Justification"],
    ["Moyenne et score d'un candidat (officiels)", "Calcul", "SOAP", "Contrat WSDL strict, types XSD, erreurs typées (SOAP Fault)"],
    ["Étudiants, notes, offres, langues, certificats", "Notes", "REST + MySQL", "Ressources + verbes HTTP, JSON léger, codes de statut"],
    ["Relevé et CV échangés", "Relevés", "XML + XSD", "Format auto-descriptif, validable, interrogeable (XPath)"],
  ], 0.55, 2.1, [3.6, 1.15, 1.5, 6.0], { rowH: 0.48, fs: 12.5, c0: B.text, b0: true });
  const couches = [["serveur", "publication : Endpoint.publish · @ApplicationPath", "64748B"], ["service", "exposition : @WebService · @Path", B.soap],
    ["metier", "règles : CalculScore, ClassementMetier, 404 / 409 / 422", B.gold], ["dao", "persistance : EntityManager (JPA)", B.rest], ["model", "données : @Entity · @XmlRootElement", B.xml]];
  txt(s, "Couches (identiques au cours)", 0.55, 4.3, 6, 0.35, { fontSize: 14, bold: true, color: B.gold });
  couches.forEach(([n, d, c], i) => {
    const y = 4.7 + i * 0.45;
    s.addShape(pres.shapes.ROUNDED_RECTANGLE, { x: 0.55, y, w: 1.3, h: 0.38, rectRadius: 0.06, fill: { color: c }, line: { color: c } });
    txt(s, n, 0.55, y, 1.3, 0.38, { fontFace: M, fontSize: 12.5, bold: true, color: "FFFFFF", align: "center", valign: "middle" });
    txt(s, d, 2.0, y, 4.9, 0.38, { fontSize: 12.5, valign: "middle" });
  });
  card(s, 7.1, 4.3, 5.7, 2.6, { fill: B.surface });
  txt(s, "Interopérabilité", 7.35, 4.45, 5.2, 0.35, { fontSize: 14, bold: true, color: B.xml });
  puces(s, ["HTTP + JSON / XML / SOAP : appelables depuis Java, Python, .NET, un navigateur…",
    "Contrats publiés : WSDL (SOAP), URI documentées (REST), XSD (relevé et CV)",
    "Couplage faible : on peut changer la règle du score sans toucher au service Notes"], 7.35, 4.88, 5.25, 1.95);
}

// ═════════════════════════ 7. MODÈLE DE DONNÉES ═════════════════════════
{
  const s = base(`[Ahmed · 1 min] Partie employabilité, en commençant par les données. En gris, les trois tables de départ : étudiants, matières et notes. En or, les sept nouvelles.
Une compétence, par exemple JAVA ou C, est alimentée par une ou plusieurs matières : la matière garde une clé étrangère vers sa compétence. Une compétence peut être transversale, comme l'Anglais. Nous avons ajouté la matière PRG201, Programmation C, pour que la compétence C vienne aussi des notes.
Chaque étudiant a des langues, avec un niveau du Cadre européen, et des certificats. Une offre a un type, stage ou emploi, un nombre de places, un niveau de langue exigé, des critères pondérés et des certificats valorisés avec un bonus.
La base protège la cohérence : une langue une seule fois par étudiant, un poids entre 1 et 100, un critère une seule fois par offre. La somme des poids à 100 est contrôlée par la couche métier, avec une erreur 422.`);
  header(s, 1, "Le modèle de données : 3 tables existantes, 7 nouvelles", "database/notafss.sql · clés étrangères, UNIQUE, CHECK, ENUM", AHMED);
  const box = (x, y, nom, champs, neuf) => {
    card(s, x, y, 2.3, 1.0, { line: neuf ? B.gold : "B8C2D4", lw: neuf ? 1.5 : 1, fill: neuf ? "FFFBF2" : B.surface });
    txt(s, nom, x + 0.12, y + 0.07, 2.1, 0.3, { fontFace: M, fontSize: 11.5, bold: true, color: neuf ? B.gold : B.muted });
    txt(s, champs, x + 0.12, y + 0.4, 2.1, 0.55, { fontSize: 10, color: B.text });
  };
  const X = [0.55, 3.15, 5.75], Y = [2.15, 3.45, 4.75, 6.05];
  box(X[0], Y[0], "etudiants", "matricule (UNIQUE)\nnom, prénom, email", false);
  box(X[1], Y[0], "notes", "étudiant × matière (UNIQUE)\nvaleur 0..20", false);
  box(X[2], Y[0], "matieres", "code, coefficient\n+ competence_id →", false);
  box(X[0], Y[1], "langues_etudiant", "etudiant_id → · langue\nniveau ENUM A1..C2", true);
  box(X[2], Y[1], "competences", "code (JAVA, XML, C…)\ntransversale BOOLEAN", true);
  box(X[0], Y[2], "certificats_etudiant", "etudiant_id → · certificat_id →\nannée", true);
  box(X[1], Y[2], "offres", "référence, type STAGE|EMPLOI\nplaces ≥ 1, langue, niveau_min", true);
  box(X[2], Y[2], "criteres", "offre_id → · competence_id →\npoids 1..100", true);
  box(X[0], Y[3], "certificats", "code (ORA-JSE17, CCNA…)\nnom, organisme", true);
  box(X[1], Y[3], "offre_certificats", "offre_id → · certificat_id →\nbonus 0..10", true);
  arrow(s, 2.87, 2.65, 3.13, 2.65, "8A94AB", { noHead: true });
  arrow(s, 5.47, 2.65, 5.73, 2.65, "8A94AB", { noHead: true });
  arrow(s, 6.9, 3.17, 6.9, 3.43, B.gold, { noHead: true });
  arrow(s, 5.47, 5.25, 5.73, 5.25, B.gold, { noHead: true });
  arrow(s, 6.9, 4.47, 6.9, 4.73, B.gold, { noHead: true });
  arrow(s, 4.3, 5.77, 4.3, 6.03, B.gold, { noHead: true });
  arrow(s, 2.87, 6.55, 3.13, 6.55, B.gold, { noHead: true });
  arrow(s, 1.7, 5.77, 1.7, 6.03, B.gold, { noHead: true });
  arrow(s, 1.7, 3.17, 1.7, 3.43, B.gold, { noHead: true });
  code(s, "sql", 8.35, 2.15, 4.45, 3.4, "right");
  card(s, 8.35, 5.75, 4.45, 1.3, { fill: B.waBg, line: "F4D9A8" });
  txt(s, [{ text: "Jeu de test", options: { bold: true, color: B.gold, breakLine: true } },
    { text: "7 compétences · 5 certificats · 3 offres (entreprises fictives) : NovaSoft Sfax, Atlas Digital Tunisie, Sfax Telecom Lab", options: { color: B.text } }],
    8.55, 5.82, 4.1, 1.15, { fontSize: 11.5, valign: "middle" });
}

// ═════════════════════════ 8. RÈGLES DU SCORE ═════════════════════════
{
  const s = base(`[Yassine · 1 min 10] Voici les règles du score, appliquées par le service SOAP, toujours dans le même ordre.
Un : la validation. Chaque poids est entre 1 et 100 et leur somme vaut exactement 100, sinon le service renvoie une SOAP Fault.
Deux : le seuil de langue. Si l'offre exige l'Anglais B1 et que l'étudiant a A2, il est éliminé : c'est éliminatoire, le score vaut 0.
Trois : la règle du type d'offre, celle proposée par l'enseignante. Pour un stage, les compétences transversales sont retirées et les autres poids sont ramenés à 100. Pour un emploi, tout compte.
Quatre : le score de base, la somme des poids effectifs multipliés par les pourcentages de l'étudiant. Une compétence sans note compte pour 0, et le dossier est signalé incomplet.
Cinq : le bonus des certificats valorisés, avec un plafond à 100.
Exemple réel du jeu de test : pour le stage Java/XML, l'Anglais à 10 % est retiré, Java passe de 35 à 38,9 %, et Yassine obtient 80,8 plus 5 de bonus Oracle, soit 85,8.`);
  header(s, 1, "Les règles du score : 5 étapes, un seul calcul officiel", "Implémentées dans le service SOAP (metier/CalculScore) · 15 tests unitaires", YASSINE);
  const e = [["Valider", "poids 1..100\nsomme = 100\nsinon SOAP Fault", B.red], ["Seuil de langue", "niveau < exigé\n→ éliminé\nscore = 0", B.red],
    ["Stage ou emploi", "stage : transversales\nretirées, poids\nramenés à 100", B.gold], ["Score de base", "Σ poids effectif × %\nnon évaluée = 0\n(« incomplet »)", B.rest],
    ["Bonus", "+ certificats\nvalorisés\nplafond 100", B.soap]];
  e.forEach(([t, d, c], i) => {
    const x = 0.55 + i * 2.5;
    card(s, x, 2.15, 2.25, 1.85, { line: c, lw: 1.5 });
    badge(s, i + 1, x + 0.15, 2.28, c, 0.42);
    txt(s, t, x + 0.65, 2.28, 1.55, 0.42, { fontSize: 14, bold: true, valign: "middle", color: c });
    txt(s, d, x + 0.18, 2.85, 1.95, 1.05, { fontSize: 12, color: B.text });
    if (i < 4) arrow(s, x + 2.27, 3.07, x + 2.48, 3.07, B.dim);
  });
  code(s, "CalculScore", 0.55, 4.25, 7.3, 2.75);
  card(s, 8.1, 4.25, 4.7, 2.75, { fill: B.surface, line: B.gold, lw: 1.5 });
  txt(s, "Exemple · Essafi · OFF-2027-014 (stage)", 8.35, 4.35, 4.3, 0.33, { fontSize: 12.5, bold: true, color: B.gold });
  txt(s, [
    { text: "ANG 10 % retiré → 90 % restants", options: { breakLine: true } },
    { text: "JAVA 35 → 38,9 % · XML 30 → 33,3 %", options: { breakLine: true } },
    { text: "BD 15 → 16,7 % · GL 10 → 11,1 %", options: { breakLine: true } },
    { text: "(35×80 + 30×85 + 15×75 + 10×80) / 90", options: { breakLine: true, fontFace: M, fontSize: 11 } },
    { text: "base 80,8 + bonus Oracle 5 = ", options: {} }, { text: "85,8", options: { bold: true, color: B.rest, fontSize: 18 } }],
    8.35, 4.75, 4.3, 2.15, { fontSize: 12.5, paraSpaceAfter: 4 });
}

// ═════════════════════════ 9. CLASSEMENT ═════════════════════════
{
  const s = base(`[Yassine · 1 min] À partir des scores, le service Notes classe les candidats. Il appelle calculerScore pour chaque étudiant, trie par score, départage une égalité par la moyenne générale puis par le matricule, et applique les places.
Voici le classement réel du jeu de test pour le stage Java/XML, deux places, Anglais B1 exigé. Les deux premiers avec un score d'au moins 50 sont retenus. Les suivants au-dessus de 50 sont en liste d'attente ; Youssef est signalé incomplet car il n'a pas de note de Génie logiciel. Mariem a Anglais A2 : elle est éliminée, sans prendre de place.
Le seuil de 50 est une constante du métier. Et l'étudiant, de son côté, voit son score pour chaque offre, mais pas son rang, qui dépend des autres candidats.`);
  header(s, 1, "Le classement des candidats pour une offre", "OFF-2027-014 · Stage d'été Java / XML · NovaSoft Sfax · 2 places · Anglais ≥ B1", YASSINE);
  const dec = { RETENU: [B.rest, B.okBg, "Retenu"], LISTE_ATTENTE: ["A3660A", B.waBg, "Liste d'attente"], ELIMINE: [B.red, B.koBg, "Éliminé"] };
  const L = [["1", "Mohamed Yassine Essafi", "85,8", "RETENU", "base 80,8 + Oracle 5"], ["2", "Ahmed Salah", "74,7", "RETENU", "base 69,7 + Oracle 5"],
    ["3", "Sarra Trabelsi", "58,9", "LISTE_ATTENTE", "places déjà prises"], ["4", "Youssef Gharbi", "50,6", "LISTE_ATTENTE", "incomplet : pas de note GLO306"],
    ["5", "Mariem Karray", "0", "ELIMINE", "Anglais A2 < B1"]];
  table(s, [["#", "Étudiant", "Score", "Décision", "Explication"], ...L.map(([r, n, sc, d, ex]) => [
    { text: r, options: { bold: true, align: "center", fill: { color: d === "RETENU" ? "FDE7B5" : B.surface }, color: d === "RETENU" ? "7A4A00" : B.muted } },
    { text: n, options: { bold: true } }, { text: sc, options: { fontFace: M, align: "right", bold: true } },
    { text: dec[d][2], options: { bold: true, color: dec[d][0], fill: { color: dec[d][1] } } }, { text: ex, options: { color: B.muted } }])],
    0.55, 2.15, [0.5, 2.6, 0.85, 1.6, 2.6], { rowH: 0.52, fs: 12.5 });
  card(s, 0.55, 5.45, 8.15, 1.55, { fill: B.surface, accent: B.soap });
  txt(s, "Comment le service Notes produit ce classement", 0.85, 5.55, 7.6, 0.32, { fontSize: 13, bold: true, color: B.soap });
  [["GET /offres/1/classement", B.rest], ["5 × SOAP calculerScore", B.soap], ["tri + départage", B.gold], ["places → décisions", B.navy]].forEach(([t, c], i) => {
    const x = 0.85 + i * 1.95;
    pill(s, t, x, 6.05, 1.85, c, { h: 0.42, fs: 10.5 });
    if (i < 3) arrow(s, x + 1.86, 6.26, x + 1.95, 6.26, B.dim, { w: 1.5 });
  });
  txt(s, "metier/ClassementMetier.java · le service Notes ne recalcule jamais un score", 0.85, 6.6, 7.6, 0.3, { fontSize: 11, color: B.muted, italic: true });
  card(s, 8.95, 2.15, 3.85, 4.85, { fill: B.surface });
  txt(s, "Règles de décision", 9.2, 2.3, 3.4, 0.35, { fontSize: 14, bold: true, color: B.gold });
  puces(s, ["Tri : score ↓, puis moyenne générale (SOAP), puis matricule",
    "RETENU : les « places » premiers avec score ≥ 50",
    "LISTE D'ATTENTE : les autres ≥ 50",
    "NON RETENU : score < 50",
    "ÉLIMINÉ : niveau de langue insuffisant, ne prend pas de place",
    "Incomplet : signalé, sans changer la décision"], 9.2, 2.75, 3.45, 4.1, { fontSize: 12 });
}

// ═════════════════════════ 10. XML & XSD ═════════════════════════
{
  const s = base(`[Yassine · 1 min] Partie XML. Nous produisons maintenant deux documents officiels. Le relevé de notes, déjà présenté, et le CV d'employabilité, à droite : l'étudiant, sa moyenne, ses compétences en pourcentage, ses langues et ses certificats.
Le schéma cv.xsd valide les valeurs, pas seulement la structure. Le niveau de langue fait partie d'une liste fermée, de A1 à C2 : un niveau D1 est rejeté. Un pourcentage est un décimal entre 0 et 100 avec une décimale au plus. Et xs:unique interdit de citer deux fois la même compétence. Dans le plan d'études, xs:key et xs:keyref garantissent qu'une matière cite un enseignant qui existe.
Comme pour le relevé, le CV n'est pas écrit à la main : le service Relevés le produit avec JAXB à partir du profil reçu du service Notes, et le valide avec le schéma avant de l'envoyer.`);
  header(s, 2, "Modéliser en XML, valider avec XSD : relevé et CV", "releve.xsd · cv.xsd · plan_etudes.xsd : types, restrictions, unicité, clés", YASSINE);
  code(s, "releve_xsd", 0.55, 2.1, 6.6, 4.9);
  code(s, "releve_xml", 7.4, 2.1, 5.4, 2.9);
  const r = [["enumeration", "niveau CECRL A1..C2, mention"], ["min/maxInclusive + fractionDigits", "note 0..20, pourcentage 0..100"], ["xs:unique", "une compétence une seule fois"], ["xs:key / xs:keyref", "enseignant existant (plan d'études)"]];
  r.forEach(([a, b], i) => {
    const y = 5.2 + i * 0.44;
    card(s, 7.4, y, 5.4, 0.38, { accent: B.xml });
    txt(s, a, 7.6, y, 2.75, 0.38, { fontFace: M, fontSize: 10.5, color: B.xml, valign: "middle" });
    txt(s, b, 10.4, y, 2.35, 0.38, { fontSize: 11, valign: "middle" });
  });
}

// ═════════════════════════ 11. XPATH ═════════════════════════
{
  const s = base(`[Yassine · 50 s] Notre programme XmlDemo valide les trois documents, puis essaie des documents volontairement faux : une note de 25, un enseignant inexistant, un CV avec un niveau D1 ou une compétence à 120 %. Tous sont rejetés, avec le nom de la règle violée.
Ensuite nous interrogeons les documents avec XPath. Sur le CV : les compétences à 80 % ou plus, le niveau d'anglais, le nombre de certificats. Une entreprise pourrait filtrer des CV de cette façon.
Dans l'application, ces requêtes sont exposées en REST : on envoie l'expression, le service Relevés renvoie les résultats en JSON, et une expression invalide renvoie 400.`);
  header(s, 2, "Valider et interroger : XSD en action, XPath sur le CV", "Sortie réelle de XmlDemo (JAXP) · 14 requêtes documentées dans xml/requetes_xpath.md", YASSINE);
  code(s, "xmldemo", 0.55, 2.1, 7.4, 3.55);
  table(s, [
    ["Question", "Expression XPath (CV)"],
    ["Compétences ≥ 80 %", "//competence[pourcentage >= 80]/@code"],
    ["Niveau d'anglais", "//langue[. = 'Anglais']/@niveau"],
    ["Nombre de certificats", "count(//certificat)"],
    ["Non évaluées", "//competence[@evaluee = 'false']/nom"],
    ["Meilleure compétence", "//competence[not(pourcentage < //competence/pourcentage)]"],
  ], 8.2, 2.1, [1.7, 2.9], { rowH: 0.58, fs: 11, head: B.xml, c0: B.xml, b0: true, monoCols: [1] });
  card(s, 0.55, 5.9, 12.25, 1.0, { fill: B.surface, accent: B.xml });
  txt(s, [{ text: "Dans l'application  ", options: { bold: true, color: B.xml } },
          { text: "GET /notafss-releves/api/cv/1/xpath?expr=count(//certificat)", options: { fontFace: M, color: B.text } },
          { text: "  →  {\"resultats\":[\"2\"]}   ·   expression invalide → 400", options: { color: B.muted } }],
    0.85, 5.9, 11.8, 1.0, { fontSize: 13, valign: "middle" });
}

// ═════════════════════════ 12. SOAP : EXPOSITION ═════════════════════════
{
  const s = base(`[Yassine · 1 min] Partie SOAP, en suivant le cycle de vie d'un service web avec notre nouvelle opération calculerScore. Première étape : l'exposition par annotations.
L'interface ICalculWS est le contrat. WebService lui donne son nom et son espace de noms ; WebMethod nomme chaque opération ; WebParam et WebResult nomment les éléments XML. Nous avons simplement ajouté calculerScore au contrat existant, avec son exception déclarée.
La classe CalculWS implémente ce contrat grâce à endpointInterface, et elle délègue à la couche métier, ici CalculScore. ServeurJWS publie le service avec Endpoint.publish, sans serveur d'application. Ajouter une opération n'a rien cassé : calculerMoyenne fonctionne comme avant.`);
  header(s, 3, "Étape 1 · Exposer calculerScore par annotations", "Contrat (interface) séparé de l'implémentation · délégation à la couche métier", YASSINE);
  code(s, "ICalculWS", 0.55, 2.1, 6.45, 3.0);
  code(s, "CalculWS", 7.2, 2.1, 5.6, 2.9);
  table(s, [
    ["Annotation", "Placée sur", "Effet dans le WSDL"],
    ["@WebService(name, targetNamespace)", "interface ICalculWS", "<portType name=\"ICalculWS\">"],
    ["@WebService(endpointInterface, serviceName, portName)", "classe CalculWS", "<service>, <port>"],
    ["@WebMethod(operationName = \"calculerScore\")", "méthode", "<operation name=\"calculerScore\">"],
    ["@WebParam(\"demande\") / @WebResult(\"resultat\")", "paramètre, retour", "éléments <demande>, <resultat>"],
  ], 0.55, 5.3, [5.0, 2.4, 4.85], { rowH: 0.33, fs: 11, head: B.soap, c0: B.soap, monoCols: [0, 2] });
}

// ═════════════════════════ 13. SOAP : JAXB & WSDL ═════════════════════════
{
  const s = base(`[Yassine · 1 min] Deuxième étape : les objets échangés et le contrat. La demande de score est un objet DemandeScore qui contient une liste de critères, chacun avec sa compétence, son poids, le pourcentage de l'étudiant et un indicateur transversale. Le résultat est un ResultatScore avec le détail par critère. Ces classes sont annotées JAXB, qui les convertit en XML dans le message SOAP.
L'exception CriteresInvalidesException est annotée WebFault : elle apparaît dans le WSDL comme un fault, et le client la reçoit comme une SOAP Fault typée.
À la publication, JAX-WS génère le WSDL. On y voit la nouvelle opération calculerScore, avec son entrée, sa sortie et son fault. Et le schéma ?xsd=1 décrit demandeScore : par exemple niveauRequis a minOccurs 0, car une offre peut ne demander aucune langue, et critere peut se répéter.
(Capture réelle : le WSDL tel que notre service l'a publié sur le port 8081.)`);
  header(s, 3, "Étape 2 · Objets JAXB et contrat WSDL généré", "http://localhost:8081/NotaFSS/CalculService?wsdl  ·  types XSD : ?xsd=1", YASSINE);
  txt(s, "WSDL publié par ServeurJWS · opération calculerScore (input, output, fault)", 0.55, 2.02, 12.25, 0.3, { fontSize: 12.5, bold: true, color: B.soap });
  reel(s, "wsdl", 0.55, 2.38, 12.25, 0.9);
  const m = [["DemandeScore", "typeOffre, niveaux, critere*, bonus*"], ["CritereScore", "competence, poids, pourcentage?, transversale"],
    ["ResultatScore", "score, base, bonus, incomplet, elimine, detail*"], ["@WebFault CriteresInvalides", "exception → <fault> + SOAP Fault"]];
  txt(s, "Classes JAXB (model/)", 0.55, 3.55, 6, 0.35, { fontSize: 14, bold: true, color: B.soap });
  m.forEach(([a, b], i) => {
    const y = 4.0 + i * 0.7;
    card(s, 0.55, y, 6.3, 0.58, { accent: B.soap });
    txt(s, a, 0.8, y, 2.9, 0.58, { fontFace: M, fontSize: 11.5, color: B.soap, valign: "middle", bold: true });
    txt(s, b, 3.75, y, 3.0, 0.58, { fontSize: 11.5, valign: "middle" });
  });
  table(s, [["Élément WSDL / XSD", "Vient de…"], ["operation calculerScore", "@WebMethod + @WebParam / @WebResult"], ["fault", "@WebFault CriteresInvalidesException"],
    ["minOccurs=\"0\"", "champ facultatif (Double, String null)"], ["maxOccurs=\"unbounded\"", "List<CritereScore>, List<Double>"]],
    7.1, 3.55, [2.6, 3.1], { rowH: 0.4, fs: 11, head: B.soap, c0: B.soap, monoCols: [0] });
  card(s, 7.1, 5.85, 5.7, 1.1, { fill: B.vioBg, line: "DDD0FB", accent: B.soap });
  txt(s, "Ce contrat n'est pas écrit à la main : JAX-WS le génère à la publication (Endpoint.publish), à partir des annotations.",
    7.4, 5.85, 5.3, 1.1, { fontSize: 12, valign: "middle" });
}

// ═════════════════════════ 14. SOAP : CYCLE DE VIE ═════════════════════════
{
  const s = base(`[Yassine · 1 min 10] Troisième étape : la consommation par un client, avec le proxy.
Après l'ajout de calculerScore, nous relançons wsimport sur le WSDL. Il régénère le proxy, aussi appelé stub, et les classes DemandeScore et ResultatScore côté client. Dans le service Notes, on appelle simplement proxy.calculerScore, comme une méthode locale.
Le cycle complet : un, le classement appelle la méthode sur le proxy. Deux, le proxy sérialise la demande avec JAXB dans une enveloppe SOAP. Trois, il l'envoie en HTTP POST. Quatre, côté serveur, le skeleton de JAX-WS décode le message. Cinq, il appelle CalculWS, qui délègue à CalculScore. Six, le résultat est renvoyé dans une réponse SOAP. Sept, le proxy le désérialise en objet ResultatScore. Si la demande est invalide, le client reçoit une exception Java typée, que nous traduisons en HTTP 422.`);
  header(s, 3, "Étape 3 · Consommer via un proxy : le cycle de vie", "wsimport régénère le proxy (stub) depuis le WSDL ; JAX-WS fournit le skeleton côté serveur", YASSINE);
  card(s, 0.55, 2.1, 4.1, 2.85, { line: B.rest });
  txt(s, "CLIENT · service Notes", 0.55, 2.17, 4.1, 0.32, { fontSize: 11, bold: true, color: B.rest, align: "center", charSpacing: 2 });
  card(s, 0.8, 2.55, 3.6, 0.65, { fill: B.surface2 });
  txt(s, "ClassementMetier → Gateway", 0.8, 2.55, 3.6, 0.65, { fontFace: M, fontSize: 12, bold: true, align: "center", valign: "middle" });
  card(s, 0.8, 3.8, 3.6, 0.85, { fill: B.vioBg, line: B.soap });
  txt(s, [{ text: "Proxy (stub)", options: { bold: true, color: B.soap, breakLine: true } }, { text: "généré par wsimport", options: { fontSize: 11, color: B.muted } }], 0.8, 3.8, 3.6, 0.85, { fontSize: 14, align: "center", valign: "middle" });
  arrow(s, 2.6, 3.22, 2.6, 3.77, B.text); badge(s, 1, 2.75, 3.3, B.gold, 0.34);
  card(s, 8.7, 2.1, 4.1, 2.85, { line: B.soap });
  txt(s, "SERVEUR · service Calcul", 8.7, 2.17, 4.1, 0.32, { fontSize: 11, bold: true, color: B.soap, align: "center", charSpacing: 2 });
  card(s, 8.95, 3.8, 3.6, 0.85, { fill: B.vioBg, line: B.soap });
  txt(s, [{ text: "Skeleton", options: { bold: true, color: B.soap, breakLine: true } }, { text: "généré par JAX-WS (jaxws-rt)", options: { fontSize: 11, color: B.muted } }], 8.95, 3.8, 3.6, 0.85, { fontSize: 14, align: "center", valign: "middle" });
  card(s, 8.95, 2.55, 3.6, 0.65, { fill: B.surface2 });
  txt(s, "CalculWS → CalculScore", 8.95, 2.55, 3.6, 0.65, { fontFace: M, fontSize: 12.5, bold: true, align: "center", valign: "middle" });
  arrow(s, 10.75, 3.77, 10.75, 3.22, B.text); badge(s, 5, 10.9, 3.3, B.gold, 0.34);
  arrow(s, 4.42, 4.0, 8.92, 4.0, B.soap);
  txt(s, "HTTP POST · <cal:calculerScore><demande>…", 4.5, 3.65, 4.4, 0.3, { fontSize: 11.5, color: B.soap, align: "center" });
  arrow(s, 8.92, 4.45, 4.42, 4.45, B.soap, { dash: true });
  txt(s, "réponse <resultat> (ou SOAP Fault)", 4.5, 4.53, 4.4, 0.3, { fontSize: 11.5, color: B.muted, align: "center" });
  badge(s, 2, 4.5, 3.3, B.gold, 0.34); badge(s, 3, 6.5, 3.3, B.gold, 0.34); badge(s, 4, 8.2, 3.3, B.gold, 0.34);
  badge(s, 6, 8.2, 4.9, B.gold, 0.34); badge(s, 7, 4.5, 4.9, B.gold, 0.34);
  card(s, 5.15, 2.1, 3.05, 0.75, { fill: B.waBg, line: B.gold });
  txt(s, [{ text: "WSDL = contrat", options: { bold: true, color: B.gold, breakLine: true } }, { text: "…/CalculService?wsdl", options: { fontFace: M, fontSize: 10.5, color: B.muted } }], 5.15, 2.1, 3.05, 0.75, { fontSize: 13, align: "center", valign: "middle" });
  arrow(s, 5.12, 2.5, 4.43, 3.95, B.gold, { dash: true }); txt(s, "wsimport", 4.72, 2.87, 1.0, 0.3, { fontSize: 10.5, bold: true, color: B.gold });
  arrow(s, 8.68, 2.5, 8.23, 2.5, B.gold, { dash: true });
  code(s, "proxy", 0.55, 5.2, 7.0, 1.82);
  const st = ["① appel Java sur le proxy", "② JAXB : DemandeScore → XML SOAP", "③ HTTP POST vers l'URL du port", "④ skeleton : décode le message", "⑤ CalculWS → CalculScore (métier)", "⑥ ResultatScore → réponse SOAP", "⑦ proxy : XML → objet Java"];
  txt(s, st.map((t, i) => ({ text: t, options: { breakLine: i < st.length - 1 } })), 7.8, 5.2, 5.0, 1.82, { fontSize: 12, color: B.text, paraSpaceAfter: 1 });
}

// ═════════════════════════ 15. SOAP : TESTS & FAULT ═════════════════════════
{
  const s = base(`[Yassine · 50 s] Quatrième étape : les tests avec SoapUI, à partir de l'URL du WSDL. La requête de gauche est celle du stage Java/XML : le type STAGE, le niveau exigé et celui de l'étudiant, les critères, et un bonus. La réponse donne 85,8, avec le détail : le critère Anglais est marqué retire à true et son poids effectif vaut 0.
Le cas d'erreur : si les poids font 90 au lieu de 100, la couche métier lève CriteresInvalidesException, et le client reçoit une SOAP Fault avec un message lisible et un détail typé. Côté service Notes, elle devient une erreur HTTP 422 ; si le service Calcul est arrêté, une 503. Dans tous les cas, l'utilisateur voit un message clair.
Les requêtes sont fournies dans le dossier tests/soapui, avec les assertions à poser. (Captures réelles de SoapUI sur notre service.)`);
  header(s, 3, "Étape 4 · Tester avec SoapUI et gérer les erreurs", "Requêtes fournies dans tests/soapui/ · assertions SOAP Response, SOAP Fault, XPath Match", YASSINE);
  txt(s, "Requête SoapUI · stage Java / XML", 0.55, 2.02, 6, 0.3, { fontSize: 12.5, bold: true, color: B.soap });
  reel(s, "soap_requete", 0.55, 2.38, 6.7, 2.5);
  txt(s, "Réponse : score 85,8 · détail par critère", 7.55, 2.02, 5.3, 0.3, { fontSize: 12.5, bold: true, color: B.rest });
  reel(s, "soap_reponse", 7.55, 2.38, 5.25, 4.62, "center");
  txt(s, "Poids = 90 %  →  SOAP Fault CriteresInvalides", 0.55, 5.03, 6.7, 0.3, { fontSize: 12.5, bold: true, color: B.red });
  reel(s, "soap_fault", 0.55, 5.38, 4.4, 1.62);
  card(s, 5.05, 5.38, 2.2, 1.62, { fill: B.koBg, line: "F6C9C9", accent: B.red });
  txt(s, [{ text: "Côté REST", options: { bold: true, color: B.red, breakLine: true } },
          { text: "Fault → HTTP 422", options: { fontFace: M, breakLine: true } },
          { text: "Calcul arrêté → 503", options: { fontFace: M } }],
    5.25, 5.42, 1.95, 1.55, { fontSize: 11, valign: "middle", paraSpaceAfter: 2 });
}

// ═════════════════════════ 16. REST : RESSOURCES ═════════════════════════
{
  const s = base(`[Ahmed · 1 min] Partie REST. Le service Notes expose maintenant, en plus des étudiants, matières et notes, les ressources de l'employabilité : le profil de compétences d'un étudiant, ses langues et ses certificats, les offres, et le classement d'une offre.
Chaque action utilise le bon verbe et le bon code : 201 avec l'en-tête Location pour une création, 204 pour une suppression, 400 pour une donnée invalide comme un niveau B3, 404 pour une ressource absente, 409 pour un doublon comme une langue déjà saisie, et 422 quand les poids d'une offre ne font pas 100.
Deux routes déclenchent le SOAP : le résultat d'un étudiant, et le classement d'une offre. Si le service Calcul ne répond pas, elles renvoient 503. Les erreurs sont toujours en JSON.`);
  header(s, 4, "Un service RESTful : ressources, verbes, codes", "Jersey (JAX-RS) dans Tomcat · @ApplicationPath(\"/api\") · JSON (JSON-B) · 16 nouvelles routes", AHMED);
  code(s, "EtudiantResource", 0.55, 2.1, 6.2, 4.9);
  const rows = [["GET", "/etudiants/{id}/competences", "200 · 404"], ["POST", "/etudiants/{id}/langues", "201 · 400 · 409"], ["POST", "/etudiants/{id}/certificats", "201 · 404 · 409"],
    ["POST", "/offres", "201 · 400 · 409 · 422"], ["PUT", "/offres/{id}", "200 · 404 · 422"], ["GET", "/offres/{id}/classement", "200 · 404 · 503"],
    ["GET", "/etudiants/{id}/offres", "200 · 404 · 503"], ["…", "/etudiants · /matieres · /notes", "CRUD de la v1"]];
  const mc = { GET: "15803D", POST: "B45309", PUT: "1D4ED8", DELETE: "B91C1C", "…": B.dim };
  rows.forEach(([m, u, c], i) => {
    const y = 2.1 + i * 0.56;
    card(s, 7.0, y, 5.8, 0.48, { fill: i % 2 ? B.surface2 : B.surface });
    s.addShape(pres.shapes.ROUNDED_RECTANGLE, { x: 7.1, y: y + 0.08, w: 0.85, h: 0.32, rectRadius: 0.05, fill: { color: mc[m] }, line: { color: mc[m] } });
    txt(s, m, 7.1, y + 0.08, 0.85, 0.32, { fontFace: M, fontSize: 10, bold: true, color: "FFFFFF", align: "center", valign: "middle" });
    txt(s, u, 8.05, y, 2.9, 0.48, { fontFace: M, fontSize: 11, valign: "middle" });
    txt(s, c, 10.85, y, 1.88, 0.48, { fontSize: 10.5, color: B.muted, valign: "middle", align: "right" });
  });
  txt(s, "Erreurs toujours en JSON : {\"status\", \"erreur\", \"message\"}", 7.0, 6.65, 5.8, 0.35, { fontSize: 12, color: B.rest, italic: true });
}

// ═════════════════════════ 17. CRUD & COHÉRENCE ═════════════════════════
{
  const s = base(`[Ahmed · 1 min] Le CRUD reste complet, de bout en bout : la ressource appelle le métier, qui appelle le DAO, qui utilise l'EntityManager de JPA, et Hibernate produit le SQL.
Pour les offres, il y a une subtilité. Une offre contient ses critères en cascade. Quand on la modifie avec PUT, on remplace tous ses critères : le DAO supprime d'abord les anciens et force l'écriture avec flush, avant d'insérer les nouveaux. Sinon la contrainte d'unicité offre-compétence serait violée.
La cohérence est assurée à deux niveaux : la couche métier valide, avec 400, 404, 409 et 422, et la base protège avec ses contraintes UNIQUE, CHECK, ENUM et ses clés étrangères. Nous avons 59 tests unitaires sur ce service.
Et les tests d'intégration : la collection Postman exécute 48 requêtes sur le vrai serveur, 71 tests sur 71 réussis (capture réelle). En haut à droite, l'offre à 90 % est refusée avec un 422 et un message JSON clair.`);
  header(s, 4, "CRUD de bout en bout et cohérence des données", "REST → métier → DAO (JPA) → MySQL · validation + contraintes de la base", AHMED);
  table(s, [["CRUD", "HTTP", "DAO / JPA", "SQL"], ["Create", "POST", "save() → persist (+ critères en cascade)", "INSERT"], ["Read", "GET", "findById() / findAll() → find", "SELECT"],
    ["Update", "PUT", "update() → vider, flush, ajouter", "DELETE + INSERT"], ["Delete", "DELETE", "delete() → remove (cascade)", "DELETE"]],
    0.55, 2.1, [0.85, 0.85, 3.25, 1.4], { rowH: 0.42, fs: 11, head: B.rest, c0: B.rest, b0: true, monoCols: [2] });
  txt(s, "Postman · collection complète sur le vrai serveur : 71 tests sur 71", 0.55, 4.33, 6.3, 0.3, { fontSize: 12, bold: true, color: B.rest });
  reel(s, "postman_run_crop", 0.55, 4.68, 6.3, 2.32);
  txt(s, "Postman · POST /offres avec des poids à 90 % → 422", 7.0, 2.2, 5.8, 0.3, { fontSize: 12, bold: true, color: B.red });
  reel(s, "postman_422_crop", 7.0, 2.6, 5.8, 1.7);
  card(s, 7.0, 4.55, 5.8, 2.45, { fill: B.surface });
  txt(s, "Qui protège quoi ?", 7.25, 4.65, 5.3, 0.35, { fontSize: 14, bold: true, color: B.rest });
  table(s, [["Règle", "Métier", "Base"], ["Somme des poids = 100", "422", "—"], ["Poids 1..100, niveau A1..C2", "400", "CHECK / ENUM"],
    ["Langue, certificat, référence en double", "409", "UNIQUE"], ["Étudiant, offre absents", "404", "clé étrangère"]],
    7.25, 5.05, [2.9, 0.9, 1.5], { rowH: 0.36, fs: 10.5, head: B.navy });
}

// ═════════════════════════ 18. IHM ═════════════════════════
{
  const s = base(`[Ahmed · 1 min] L'interface graphique a été refaite dans une identité que nous avons appelée « Campus clair » : barre latérale bleu nuit, contenu clair lisible au vidéoprojecteur, et les couleurs de nos services, vert pour REST, violet pour SOAP, cyan pour XML.
Un sélecteur en haut change de point de vue. Côté entreprise ou faculté : les offres, avec un formulaire qui calcule le total des poids en direct et bloque l'enregistrement tant qu'il ne fait pas 100 %, et le classement, avec le détail du score de chaque candidat. Côté étudiant : son profil de compétences, ses langues et certificats, les offres classées par score, et son CV XML.
Les six écrans de la première version sont toujours là, dans le groupe Scolarité.`);
  header(s, 5, "Une interface « Campus clair » à deux points de vue", "Vue entreprise / faculté · vue étudiant · consomme les services REST (qui consomment le SOAP)", AHMED);
  const shots = [["ihm2_classement", "Classement + détail du score", "vue entreprise"], ["ihm2_offre_form", "Offre : total des poids en direct", "bloqué tant que ≠ 100 %"],
    ["ihm2_mon_espace", "Mon espace", "vue étudiant : profil et offres"], ["ihm2_competences", "Compétences, langues, certificats", "calculées à partir des notes"]];
  shots.forEach(([p, t, d], i) => {
    const x = 0.55 + (i % 2) * 6.2, y = 2.1 + Math.floor(i / 2) * 2.48;
    card(s, x, y, 6.05, 2.35, { fill: B.surface });
    capture(s, p, x + 0.1, y + 0.1, 3.45);
    txt(s, t, x + 3.75, y + 0.55, 2.2, 0.75, { fontSize: 13.5, bold: true, valign: "middle" });
    txt(s, d, x + 3.75, y + 1.3, 2.2, 0.55, { fontSize: 11.5, color: B.muted });
  });
}

// ═════════════════════════ 19. DÉMO ═════════════════════════
{
  const s = base(`[Ahmed · 1 min 30 · démo en direct] Passons à la démonstration. (Cliquer sur « Ouvrir l'IHM ».)
Un : dans Compétences, je choisis Yassine : ses pourcentages viennent de ses notes ; j'ajoute une langue. Deux : dans Offres, je crée une offre ; tant que les poids ne font pas 100 %, le bouton est bloqué. Trois : j'ouvre le classement du stage Java/XML : deux retenus, deux en liste d'attente, une éliminée. Je clique sur Yassine : l'Anglais est barré, c'est la règle du stage. Quatre : je passe en vue étudiant, je vois mes offres et mon CV XML.
Cinq : j'arrête le service Calcul et je recharge le classement : message clair, 503. Six : dans SoapUI, la requête calculerScore, puis la faute avec des poids à 90.`);
  header(s, 5, "Démonstration", "Scénario de 2 minutes · données du jeu de test (database/notafss.sql)", AHMED);
  const etapes = [["Compétences", "profil de Yassine, ajout d'une langue (201, puis 409 si doublon)"], ["Offres", "nouvelle offre : bouton bloqué tant que les poids ≠ 100 %"],
    ["Classement", "OFF-2027-014 : 2 retenus, 2 en attente, 1 éliminée ; Anglais barré"], ["Vue étudiant", "Mon espace : offres compatibles, CV XML validé"],
    ["Panne", "ServeurJWS arrêté → 503 « Service Calcul indisponible »"], ["SoapUI", "calculerScore : 85,8 puis SOAP Fault (poids = 90)"]];
  etapes.forEach(([t, d], i) => {
    const y = 2.1 + i * 0.66;
    badge(s, i + 1, 0.55, y + 0.07, i === 4 ? B.red : B.pink, 0.42);
    txt(s, t, 1.15, y, 1.9, 0.56, { fontSize: 14, bold: true, valign: "middle" });
    txt(s, d, 3.05, y, 4.3, 0.56, { fontSize: 12, color: B.muted, valign: "middle" });
  });
  capture(s, "ihm2_erreur_503", 7.6, 2.1, 5.2);
  txt(s, "Service Calcul arrêté : l'IHM affiche le code et la solution", 7.6, 5.4, 5.2, 0.3, { fontSize: 11, color: B.muted, italic: true });
  txt(s, "Liens :", 0.55, 6.32, 0.8, 0.36, { fontSize: 12, bold: true, color: B.pink, valign: "middle" });
  pill(s, "Ouvrir l'IHM", 1.35, 6.33, 1.6, B.ihm, { link: { url: "http://localhost:8080/notafss-notes/" } });
  pill(s, "WSDL", 3.05, 6.33, 0.9, B.soap, { link: { url: "http://localhost:8081/NotaFSS/CalculService?wsdl" } });
  pill(s, "Classement (JSON)", 4.05, 6.33, 2.0, B.rest, { link: { url: "http://localhost:8080/notafss-notes/api/offres/1/classement" } });
  pill(s, "CV XML n°1", 6.15, 6.33, 1.45, B.xml, { link: { url: "http://localhost:8080/notafss-releves/api/cv/1" } });
  pill(s, "Relevé XML n°1", 7.7, 6.33, 1.75, B.xml, { link: { url: "http://localhost:8080/notafss-releves/api/releves/1" } });
}

// ═════════════════════════ 20. APPLICATIONS RÉPARTIES ═════════════════════════
{
  const s = base(`[Yassine · 1 min] Dernière notion : le lien avec les applications réparties. Une application répartie fait communiquer des composants sur des machines différentes ; le middleware masque le réseau et donne l'illusion d'un appel local.
RMI le fait entre programmes Java seulement. CORBA est multi-langage, avec une interface en IDL, des stubs et des skeletons générés par idlj, et le protocole IIOP. Les services web reprennent ces idées sur les standards du Web : HTTP et XML ou JSON.
Dans NotaFSS : le contrat, c'est le WSDL, l'équivalent de l'IDL ; le proxy, c'est le stub généré par wsimport ; le skeleton, celui de JAX-WS. Et le classement d'une offre est justement un appel réparti : le service Notes appelle le service Calcul une fois par étudiant, comme s'il appelait une méthode locale.`);
  header(s, 5, "Services web et applications réparties", "Les services web sont un middleware moderne : mêmes principes que RMI et CORBA, standards du Web", YASSINE);
  table(s, [
    ["", "RMI", "CORBA", "SOAP (Calcul)", "REST (Notes, Relevés)"],
    ["Langages", "Java seulement", "multi-langages", "tous (XML)", "tous (HTTP + JSON)"],
    ["Contrat", "interface Remote", "IDL", "WSDL + XSD", "URI + formats (JSON, XML)"],
    ["Côté client", "stub", "stub (idlj)", "proxy (wsimport)", "client HTTP (fetch, JAX-RS)"],
    ["Côté serveur", "skeleton", "skeleton (ORB)", "skeleton JAX-WS", "ressource Jersey"],
    ["Transport", "JRMP", "IIOP", "HTTP + enveloppe SOAP", "HTTP (GET, POST, PUT, DELETE)"],
    ["Annuaire", "rmiregistry", "Naming Service", "UDDI → ici l'URL ?wsdl", "URL de la ressource"],
  ], 0.55, 2.1, [1.7, 1.9, 2.05, 3.0, 3.6], { rowH: 0.46, fs: 12, head: B.pink, c0: B.pink, b0: true });
  card(s, 0.55, 5.5, 12.25, 1.45, { fill: B.surface, accent: B.pink });
  txt(s, "Dans NotaFSS", 0.85, 5.6, 3, 0.32, { fontSize: 13.5, bold: true, color: B.pink });
  txt(s, [{ text: "Contrat : ", options: { bold: true } }, { text: "CalculService?wsdl   ·   " },
          { text: "Proxy : ", options: { bold: true } }, { text: "SoapCalculGateway → ICalculWS généré   ·   " }, { text: "Skeleton : ", options: { bold: true } }, { text: "jaxws-rt (ServeurJWS)   ·   " },
          { text: "Appel réparti : ", options: { bold: true } }, { text: "GET /offres/1/classement → 5 appels calculerScore   ·   " },
          { text: "Ressources REST : ", options: { bold: true } }, { text: "/api/offres/1, /api/cv/1" }], 0.85, 5.95, 11.8, 0.9, { fontSize: 12.5 });
}

// ═════════════════════════ 21. BILAN ═════════════════════════
{
  const s = base(`[Ahmed · 40 s] Pour conclure, notre répartition. Yassine s'est chargé du service Calcul, avec la nouvelle opération calculerScore et ses règles, du proxy, des tests SoapUI, et des documents XML dont le CV. Je me suis chargé du service REST, de la base de données avec les sept nouvelles tables, du profil et du classement, des tests Postman et de l'interface. Nous avons fait ensemble l'analyse du retour de l'enseignante, l'architecture et l'intégration.
[Yassine · 20 s] Le code est sur GitHub avec un README d'installation, le script SQL, les fichiers XML et les tests. Comme évolutions : l'authentification avec de vrais rôles, la candidature en ligne, et des poids différents par matière dans une même compétence. Merci pour votre attention.`);
  header(s, 5, "Bilan et répartition du binôme", "Un travail réparti à parts égales, une intégration commune", AHMED);
  card(s, 0.55, 2.1, 4.0, 2.45, { line: B.soap, lw: 1.5 });
  txt(s, "Mohamed Yassine Essafi", 0.8, 2.2, 3.6, 0.38, { fontSize: 15.5, bold: true, color: B.soap });
  puces(s, ["Service Calcul : SOAP, JAXB, Fault", "calculerScore : règles du score", "Proxy wsimport, tests SoapUI", "Relevé et CV : JAXB, XSD, XPath"], 0.8, 2.65, 3.6, 1.85);
  card(s, 4.7, 2.1, 4.0, 2.45, { line: B.rest, lw: 1.5 });
  txt(s, "Ahmed Salah", 4.95, 2.2, 3.6, 0.38, { fontSize: 15.5, bold: true, color: B.rest });
  puces(s, ["Service Notes : REST, JPA, DAO", "Base : 10 tables, jeu de test", "Profil, offres et classement", "IHM « Campus clair », Postman"], 4.95, 2.65, 3.6, 1.85);
  card(s, 8.85, 2.1, 3.95, 2.45, { line: B.gold, lw: 1.5 });
  txt(s, "Ensemble", 9.1, 2.2, 3.5, 0.38, { fontSize: 15.5, bold: true, color: B.gold });
  puces(s, ["Retour de l'enseignante → conception", "Architecture et intégration", "Présentation et vidéo", "Feedback aux autres équipes"], 9.1, 2.65, 3.5, 1.85);
  card(s, 0.55, 4.7, 6.05, 0.9, { fill: B.surface, accent: B.xml });
  txt(s, [{ text: "Dépôt GitHub  ", options: { bold: true, color: B.xml } }, { text: "README, script SQL + jeu de test, XML/XSD, tests Postman et SoapUI" }], 0.85, 4.7, 5.65, 0.9, { fontSize: 12.5, valign: "middle" });
  card(s, 6.75, 4.7, 6.05, 0.9, { fill: B.surface, accent: B.gold });
  txt(s, [{ text: "Évolutions  ", options: { bold: true, color: B.gold } }, { text: "authentification et rôles, candidature en ligne, poids par matière" }], 7.05, 4.7, 5.65, 0.9, { fontSize: 12.5, valign: "middle" });
  const k = [["3", "services"], ["104", "tests unitaires"], ["48", "requêtes Postman"], ["14", "requêtes XPath"]];
  k.forEach(([v, l], i) => {
    const x = 0.55 + i * 3.1;
    card(s, x, 5.8, 2.95, 1.15, { fill: B.surface });
    txt(s, v, x + 0.2, 5.85, 1.2, 1.05, { fontSize: 34, bold: true, color: B.navy, valign: "middle" });
    txt(s, l, x + 1.4, 5.85, 1.5, 1.05, { fontSize: 13, color: B.muted, valign: "middle" });
  });
}

// ═════════════════════════ 22. MERCI ═════════════════════════
{
  const s = base(`[Yassine & Ahmed] Merci. Nous sommes prêts pour vos questions, et nous pouvons refaire une partie de la démonstration.
Questions probables :
- Pourquoi le score est en SOAP et pas en REST ? → c'est un résultat officiel, comme la moyenne : un contrat strict et des erreurs typées garantissent le même calcul pour tous les clients.
- Comment est calculé le % d'une compétence ? → moyenne pondérée par les coefficients des notes des matières rattachées, ramenée sur 100.
- Pourquoi l'Anglais ne compte pas pour un stage ? → c'est la règle proposée par l'enseignante : les compétences transversales sont retirées et les autres poids ramenés à 100 ; pour un emploi tout compte.
- Que se passe-t-il si deux candidats ont le même score ? → départage par la moyenne générale (SOAP), puis par le matricule.`, B.navy);
  s.addShape(pres.shapes.OVAL, { x: -1.8, y: 3.6, w: 6.0, h: 6.0, fill: { color: B.navy2 }, line: { type: "none" } });
  s.addShape(pres.shapes.RECTANGLE, { x: 0, y: 7.38, w: 13.333, h: 0.12, fill: { color: B.rest }, line: { type: "none" } });
  txt(s, "Merci pour votre attention", 0.8, 2.0, 11.7, 1.0, { fontSize: 46, bold: true, color: "FFFFFF", align: "center", valign: "middle" });
  txt(s, "Questions ?", 0.8, 3.0, 11.7, 0.7, { fontSize: 26, color: "6EE7B7", align: "center", valign: "middle" });
  [["Démo IHM", "93C5FD", "http://localhost:8080/notafss-notes/"], ["WSDL", "C4B5FD", "http://localhost:8081/NotaFSS/CalculService?wsdl"], ["CV XML", "67E8F9", "http://localhost:8080/notafss-releves/api/cv/1"]]
    .forEach(([t, c, u], i) => pill(s, t, 3.6 + i * 2.1, 4.25, 1.9, c, { h: 0.5, fs: 13, link: { url: u }, fill: B.navy2 }));
  txt(s, "Mohamed Yassine Essafi  ·  Ahmed Salah  —  LSI3, Faculté des Sciences de Sfax", 0.8, 5.5, 11.7, 0.4, { fontSize: 13, color: B.onNavy, align: "center" });
  txt(s, "← Revenir au sommaire", 9.5, 6.75, 3.3, 0.4, { fontSize: 12, color: B.onNavy, align: "right", valign: "middle", hyperlink: { slide: 2, tooltip: "Sommaire" } });
}

pres.writeFile({ fileName: "../NotaFSS_Presentation.pptx" }).then(f => console.log("écrit :", f));
