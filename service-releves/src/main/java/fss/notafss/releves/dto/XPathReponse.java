package fss.notafss.releves.dto;

import java.util.List;

/** Réponse JSON d'une requête XPath : l'expression, éventuellement son titre, et les valeurs trouvées. */
public class XPathReponse {

    private String titre;
    private String expression;
    private List<String> resultats;

    public XPathReponse() {
    }

    public XPathReponse(String titre, String expression, List<String> resultats) {
        this.titre = titre;
        this.expression = expression;
        this.resultats = resultats;
    }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getExpression() { return expression; }
    public void setExpression(String expression) { this.expression = expression; }

    public List<String> getResultats() { return resultats; }
    public void setResultats(List<String> resultats) { this.resultats = resultats; }
}
