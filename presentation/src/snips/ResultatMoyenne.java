@XmlRootElement(name = "resultatMoyenne")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "resultatMoyenne",
         propOrder = {"moyenne", "mention", "decision", "totalCoefficients", "nombreMatieres"})
public class ResultatMoyenne {
    @XmlElement(required = true) private double moyenne;
    @XmlElement(required = true) private String mention;
    @XmlElement(required = true) private String decision;
    ...
}

@WebFault(name = "NotesInvalides", targetNamespace = "http://notafss.fss.tn/calcul")
public class NotesInvalidesException extends Exception { ... }
