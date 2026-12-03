package fss.notafss.releves.metier;

import fss.notafss.releves.exception.ApiException;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.util.ArrayList;
import java.util.List;

/** Interrogation d'un relevé avec XPath (JAXP) : renvoie la liste des valeurs trouvées. */
public class XPathService {

    public List<String> evaluer(Document doc, String expression) {
        if (expression == null || expression.isBlank()) {
            throw new ApiException(400, "Expression XPath vide.");
        }
        XPath xpath = XPathFactory.newInstance().newXPath();
        XPathExpression expr;
        try {
            expr = xpath.compile(expression);
        } catch (XPathExpressionException e) {
            throw new ApiException(400, "Expression XPath invalide : " + expression);
        }
        List<String> resultats = new ArrayList<>();
        try {
            // Cas général : un ensemble de nœuds (éléments ou attributs)
            NodeList noeuds = (NodeList) expr.evaluate(doc, XPathConstants.NODESET);
            for (int i = 0; i < noeuds.getLength(); i++) {
                Node n = noeuds.item(i);
                resultats.add(n.getNodeType() == Node.ATTRIBUTE_NODE ? n.getNodeValue() : n.getTextContent().trim());
            }
        } catch (XPathExpressionException e) {
            // Fonctions (count, sum, concat...) : le résultat est une valeur simple
            try {
                resultats.add(expr.evaluate(doc));
            } catch (XPathExpressionException e2) {
                throw new ApiException(400, "Expression XPath invalide : " + expression);
            }
        }
        return resultats;
    }
}
