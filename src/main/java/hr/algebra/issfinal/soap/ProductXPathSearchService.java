package hr.algebra.issfinal.soap;

import org.springframework.stereotype.Service;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

@Service
public class ProductXPathSearchService {

    private final ProductXmlService productXmlService;

    public ProductXPathSearchService(ProductXmlService productXmlService) {
        this.productXmlService = productXmlService;
    }

    public List<SoapProductView> search(String term) {
        File generatedXmlFile = productXmlService.generateXmlFile();
        var validationResult = productXmlService.validateGeneratedXml();
        if (!validationResult.valid()) {
            throw new IllegalStateException(String.join(", ", validationResult.errors()));
        }

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);

            Document document = factory.newDocumentBuilder().parse(generatedXmlFile);
            String xpathExpression = String.format("//product[contains(translate(name, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '%s') or contains(translate(description, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '%s') or contains(translate(category, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '%s')]", term.toLowerCase(), term.toLowerCase(), term.toLowerCase());
            NodeList nodeList = (NodeList) XPathFactory.newInstance().newXPath().evaluate(xpathExpression, document, XPathConstants.NODESET);

            List<SoapProductView> results = new ArrayList<>();
            for (int index = 0; index < nodeList.getLength(); index++) {
                Node node = nodeList.item(index);
                results.add(new SoapProductView(
                        text(node, "id").orElse(null),
                        text(node, "name").orElse(null),
                        text(node, "description").orElse(null),
                        decimal(node, "price").orElse(null),
                        text(node, "category").orElse(null)
                ));
            }
            return results;
        } catch (Exception exception) {
            throw new IllegalStateException("XPath search failed: " + messageOrFallback(exception, "XPath evaluation failed"), exception);
        }
    }

    private Optional<String> text(Node node, String childName) {
        for (int index = 0; index < node.getChildNodes().getLength(); index++) {
            Node candidate = node.getChildNodes().item(index);
            if (candidate.getNodeName().equals(childName)) {
                return Optional.ofNullable(candidate.getTextContent())
                        .map(String::trim)
                        .filter(value -> !value.isBlank());
            }
        }
        return Optional.empty();
    }

    private Optional<java.math.BigDecimal> decimal(Node node, String childName) {
        return text(node, childName).map(java.math.BigDecimal::new);
    }

    private static String messageOrFallback(Exception exception, String fallback) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? fallback : message;
    }
}