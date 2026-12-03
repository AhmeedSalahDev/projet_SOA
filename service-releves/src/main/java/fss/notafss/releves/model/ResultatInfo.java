package fss.notafss.releves.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/** &lt;resultat&gt;&lt;moyenne/&gt;&lt;mention/&gt;&lt;decision/&gt;&lt;totalCoefficients/&gt;&lt;/resultat&gt; */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"moyenne", "mention", "decision", "totalCoefficients"})
public class ResultatInfo {

    @XmlElement(required = true)
    private double moyenne;

    @XmlElement(required = true)
    private String mention;

    @XmlElement(required = true)
    private String decision;

    @XmlElement(required = true)
    private double totalCoefficients;

    public ResultatInfo() {
    }

    public ResultatInfo(double moyenne, String mention, String decision, double totalCoefficients) {
        this.moyenne = moyenne;
        this.mention = mention;
        this.decision = decision;
        this.totalCoefficients = totalCoefficients;
    }

    public double getMoyenne() { return moyenne; }
    public String getMention() { return mention; }
    public String getDecision() { return decision; }
    public double getTotalCoefficients() { return totalCoefficients; }
}
