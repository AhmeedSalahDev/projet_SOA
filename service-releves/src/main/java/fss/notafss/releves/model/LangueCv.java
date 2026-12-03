package fss.notafss.releves.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlValue;

/** &lt;langue niveau="B2"&gt;Anglais&lt;/langue&gt; */
@XmlAccessorType(XmlAccessType.FIELD)
public class LangueCv {

    @XmlAttribute(required = true)
    private String niveau;

    @XmlValue
    private String langue;

    public LangueCv() {
    }

    public LangueCv(String langue, String niveau) {
        this.langue = langue;
        this.niveau = niveau;
    }

    public String getLangue() { return langue; }
    public String getNiveau() { return niveau; }
}
