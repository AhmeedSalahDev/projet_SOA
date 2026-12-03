package fss.notafss.releves.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/** &lt;resultat&gt;&lt;moyenne/&gt;&lt;mention/&gt;&lt;/resultat&gt; (moyenne officielle calculée par le service SOAP). */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"moyenne", "mention"})
public class ResultatCv {

    @XmlElement(required = true)
    private double moyenne;

    @XmlElement(required = true)
    private String mention;

    public ResultatCv() {
    }

    public ResultatCv(double moyenne, String mention) {
        this.moyenne = moyenne;
        this.mention = mention;
    }

    public double getMoyenne() { return moyenne; }
    public String getMention() { return mention; }
}
