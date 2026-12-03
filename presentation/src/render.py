"""Rend chaque extrait de snips/ en image « fenêtre d'éditeur » (html/ puis capture Playwright dans img/)."""
import json, html, pathlib
from pygments import highlight
from pygments.lexers import JavaLexer, XmlLexer, TextLexer, SqlLexer
from pygments.formatters import HtmlFormatter
style = HtmlFormatter(style='one-dark').get_style_defs('.hl')
CSS = f"""{style}
body{{margin:0;background:transparent;font-family:'DejaVu Sans Mono',monospace}}
.win{{display:inline-block;background:#111a33;border:1px solid #2a3559;border-radius:14px;overflow:hidden;box-shadow:0 18px 50px rgba(0,0,0,.5)}}
.bar{{display:flex;align-items:center;gap:8px;padding:11px 16px;background:#0b1226;border-bottom:1px solid #2a3559}}
.d{{width:12px;height:12px;border-radius:50%}}
.t{{margin-left:14px;color:#a9b4d0;font:600 13px 'Inter',sans-serif;background:#111a33;padding:4px 12px;border-radius:6px;border:1px solid #2a3559}}
.code{{display:flex;padding:14px 22px 16px 0}}
.ln{{color:#4b5677;text-align:right;padding:0 16px 0 18px;white-space:pre;border-right:1px solid #222c4a;margin-right:16px;font-size:15px;line-height:1.5}}
pre{{margin:0;white-space:pre;color:#abb2bf;font-size:15px;line-height:1.5;font-family:inherit}}
.hl{{background:transparent}}
"""
TITRES = {'ICalculWS.java': 'service/ICalculWS.java', 'CalculWS.java': 'service/CalculWS.java + serveur/ServeurJWS.java',
          'ResultatMoyenne.java': 'model/ResultatMoyenne.java (JAXB) · exception/NotesInvalidesException.java',
          'wsdl.xml': 'CalculService?wsdl + ?xsd=1 (extraits)', 'proxy.java': 'metier/SoapCalculGateway.java (proxy wsimport)',
          'soap_requete.xml': 'Requête SOAP calculerScore (SoapUI)', 'soap_reponse.xml': 'Réponse SOAP', 'soap_fault.xml': 'SOAP Fault (poids = 90 %)',
          'releve_xsd.xml': 'releve.xsd · cv.xsd (extraits)', 'releve_xml.xml': 'GET /notafss-releves/api/cv/1 (extrait)',
          'CalculScore.java': 'metier/CalculScore.java (règles du score)', 'classement.java': 'metier/ClassementMetier.java (service Notes)',
          'xmldemo.txt': 'java XmlDemo.java', 'EtudiantResource.java': 'service/EtudiantResource.java',
          'NoteMetier.java': 'metier/NoteMetier.java', 'dao.java': 'dao/EtudiantDAO.java', 'sql.sql': 'database/notafss.sql (offres, critères)',
          'erreur409.txt': 'Postman'}
out = {}
for f in sorted(pathlib.Path('snips').iterdir()):
    code = f.read_text(encoding='utf-8').rstrip('\n')
    lex = {'.java': JavaLexer(), '.xml': XmlLexer(), '.sql': SqlLexer()}.get(f.suffix, TextLexer())
    body = highlight(code, lex, HtmlFormatter(style='one-dark', cssclass='hl', nowrap=True))
    n = code.count('\n') + 1
    term = f.suffix == '.txt'
    inner = '<div class="code">' + ('' if term else '<div class="ln">' + '\n'.join(map(str, range(1, n + 1))) + '</div>') \
        + f'<pre class="hl" style="{"padding-left:20px;color:#e2e8f8" if term else ""}">{body}</pre></div>'
    page = f"""<html><head><meta charset="utf-8"><style>{CSS}</style></head><body><div class="win" id="w"><div class="bar">
<span class="d" style="background:#ff5f57"></span><span class="d" style="background:#febc2e"></span><span class="d" style="background:#28c840"></span>
<span class="t">{html.escape(TITRES.get(f.name, f.name))}</span></div>{inner}</div></body></html>"""
    p = pathlib.Path('html') / (f.stem + '.html'); p.parent.mkdir(exist_ok=True)
    p.write_text(page, encoding='utf-8'); out[f.stem] = str(p.resolve())
json.dump(out, open('html/index.json', 'w'))
