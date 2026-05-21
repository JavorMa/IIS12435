package hr.algebra.issfinal.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "searchProductsRequest", namespace = SoapNamespaces.NAMESPACE)
@XmlAccessorType(XmlAccessType.FIELD)
public class SoapSearchRequest {

    @XmlElement(required = true)
    private String term;

    public String getTerm() {
        return term;
    }

    public void setTerm(String term) {
        this.term = term;
    }
}