package fss.notafss.client.calcul;

import fss.notafss.client.calcul.proxy.CalculService;
import fss.notafss.client.calcul.proxy.CritereScore;
import fss.notafss.client.calcul.proxy.DemandeScore;
import fss.notafss.client.calcul.proxy.ICalculWS;
import fss.notafss.client.calcul.proxy.LigneNote;
import fss.notafss.client.calcul.proxy.ResultatMoyenne;
import fss.notafss.client.calcul.proxy.ResultatScore;

import java.util.List;

/**
 * Démonstration du cycle de vie côté client : le proxy généré par wsimport
 * transforme un appel Java en requête SOAP, puis la réponse XML en objet Java.
 */
public class ClientConsole {

    public static void main(String[] args) {
        // 1. Service et port (proxy) générés à partir du WSDL
        CalculService service = new CalculService();
        ICalculWS proxy = service.getCalculPort();

        // 2. Appel normal : comme une méthode locale
        try {
            ResultatMoyenne r = proxy.calculerMoyenne(List.of(
                    ligne("SOA301", 3, 12), ligne("JEE302", 3, 15), ligne("BDA303", 2, 16)));
            System.out.println("Moyenne : " + r.getMoyenne() + " – " + r.getMention() + " – " + r.getDecision());
            System.out.println("Mention pour 15.5 : " + proxy.determinerMention(15.5));
        } catch (Exception e) {
            System.out.println("Erreur inattendue : " + e.getMessage());
        }

        // 3. Cas d'erreur : la SOAP Fault est reçue comme une exception Java
        try {
            proxy.calculerMoyenne(List.of(ligne("SOA301", 3, 25)));
        } catch (Exception e) {
            System.out.println("SOAP Fault reçue : " + e.getMessage());
        }

        // 4. Employabilité : score d'un étudiant pour un stage (Anglais transversal ignoré)
        try {
            DemandeScore d = new DemandeScore();
            d.setTypeOffre("STAGE");
            d.setNiveauRequis("B1");
            d.setNiveauEtudiant("B2");
            d.getCritere().add(critere("JAVA", 35, 80.0, false));
            d.getCritere().add(critere("XML", 30, 85.0, false));
            d.getCritere().add(critere("BD", 15, 75.0, false));
            d.getCritere().add(critere("GL", 10, 80.0, false));
            d.getCritere().add(critere("ANG", 10, 90.0, true));
            d.getBonus().add(5.0);
            ResultatScore s = proxy.calculerScore(d);
            System.out.println("Score : " + s.getScore() + " (base " + s.getBase() + " + bonus " + s.getBonus() + ")");

            // 5. Poids dont la somme ne vaut pas 100 : SOAP Fault CriteresInvalides
            d.getCritere().remove(4);
            proxy.calculerScore(d);
        } catch (Exception e) {
            System.out.println("SOAP Fault reçue : " + e.getMessage());
        }
    }

    private static CritereScore critere(String competence, int poids, Double pourcentage, boolean transversale) {
        CritereScore c = new CritereScore();
        c.setCompetence(competence);
        c.setPoids(poids);
        c.setPourcentage(pourcentage);
        c.setTransversale(transversale);
        return c;
    }

    private static LigneNote ligne(String matiere, double coefficient, double note) {
        LigneNote l = new LigneNote();
        l.setMatiere(matiere);
        l.setCoefficient(coefficient);
        l.setNote(note);
        return l;
    }
}
