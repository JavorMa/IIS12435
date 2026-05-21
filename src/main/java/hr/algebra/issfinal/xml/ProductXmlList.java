package hr.algebra.issfinal.xml;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.ArrayList;
import java.util.List;

import hr.algebra.issfinal.soap.SoapNamespaces;

@XmlRootElement(name = "products", namespace = SoapNamespaces.NAMESPACE)
@XmlAccessorType(XmlAccessType.FIELD)
public class ProductXmlList {

    @XmlElement(name = "product", namespace = SoapNamespaces.NAMESPACE)
    private List<ProductXmlEntry> products = new ArrayList<>();

    public List<ProductXmlEntry> getProducts() {
        return products;
    }

    public void setProducts(List<ProductXmlEntry> products) {
        this.products = products;
    }
}