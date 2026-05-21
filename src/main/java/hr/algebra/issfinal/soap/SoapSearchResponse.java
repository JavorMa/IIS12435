package hr.algebra.issfinal.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "searchProductsResponse", namespace = SoapNamespaces.NAMESPACE)
@XmlAccessorType(XmlAccessType.FIELD)
public class SoapSearchResponse {

    @XmlElement(name = "product")
    private List<SoapProductView> products = new ArrayList<>();

    public List<SoapProductView> getProducts() {
        return products;
    }

    public void setProducts(List<SoapProductView> products) {
        this.products = products;
    }
}