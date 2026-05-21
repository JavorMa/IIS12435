package hr.algebra.issfinal.xml;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;

import java.math.BigDecimal;

import hr.algebra.issfinal.soap.SoapNamespaces;

@XmlAccessorType(XmlAccessType.FIELD)
public class ProductXmlEntry {

    @XmlElement(required = true, namespace = SoapNamespaces.NAMESPACE)
    private String id;
    @XmlElement(required = true, namespace = SoapNamespaces.NAMESPACE)
    private String name;
    @XmlElement(namespace = SoapNamespaces.NAMESPACE)
    private String description;
    @XmlElement(namespace = SoapNamespaces.NAMESPACE)
    private BigDecimal price;
    @XmlElement(namespace = SoapNamespaces.NAMESPACE)
    private String currency;
    @XmlElement(namespace = SoapNamespaces.NAMESPACE)
    private String category;
    @XmlElement(namespace = SoapNamespaces.NAMESPACE)
    private Integer stock;
    @XmlElement(namespace = SoapNamespaces.NAMESPACE)
    private String imageUrl;
    @XmlElement(namespace = SoapNamespaces.NAMESPACE)
    private boolean active;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}