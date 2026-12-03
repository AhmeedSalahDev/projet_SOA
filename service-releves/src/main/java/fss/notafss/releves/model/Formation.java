package fss.notafss.releves.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlValue;

/** &lt;formation code="LSI3"&gt;Licence en Sciences de l'Informatique&lt;/formation&gt; */
@XmlAccessorType(XmlAccessType.FIELD)
public class Formation {

    @XmlAttribute(required = true)
    private String code;

    @XmlValue
    private String intitule;

    public Formation() {
    }

    public Formation(String code, String intitule) {
        this.code = code;
        this.intitule = intitule;
    }

    public String getCode() { return code; }
    public String getIntitule() { return intitule; }
}
