package hr.algebra.issfinal.soap;

import hr.algebra.issfinal.config.AppProperties;
import hr.algebra.issfinal.dto.ProductSummary;
import hr.algebra.issfinal.service.PublicProductService;
import hr.algebra.issfinal.validation.ValidationResult;
import hr.algebra.issfinal.validation.XmlValidationService;
import hr.algebra.issfinal.xml.ProductXmlEntry;
import hr.algebra.issfinal.xml.ProductXmlList;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Marshaller;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
public class ProductXmlService {

    private final PublicProductService productQueryService;
    private final XmlValidationService xmlValidationService;
    private final AppProperties appProperties;

    public ProductXmlService(PublicProductService productQueryService,
                             XmlValidationService xmlValidationService,
                             AppProperties appProperties) {
        this.productQueryService = productQueryService;
        this.xmlValidationService = xmlValidationService;
        this.appProperties = appProperties;
    }

    public File generateXmlFile() {
        try {
            ProductXmlList xmlList = new ProductXmlList();
            xmlList.setProducts(productQueryService.getAllProducts().stream().map(this::toXmlEntry).toList());

            String configuredPath = appProperties.getSoapGeneratedXml();
            Path outputPath = (configuredPath == null || configuredPath.isBlank())
                    ? Path.of("data", "generated-products.xml")
                    : Path.of(configuredPath);

            Path parentPath = outputPath.getParent();
            if (parentPath != null) {
                Files.createDirectories(parentPath);
            }

            File outputFile = outputPath.toFile();

            JAXBContext context = JAXBContext.newInstance(ProductXmlList.class, ProductXmlEntry.class);
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
            marshaller.marshal(xmlList, outputFile);
            return outputFile;
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to generate XML file: " + messageOrFallback(exception, "XML generation failed"), exception);
        }
    }

    public ValidationResult validateGeneratedXml() {
        File generatedXmlFile = generateXmlFile();
        try (var inputStream = new java.io.FileInputStream(generatedXmlFile)) {
            return xmlValidationService.validate(inputStream, "schemas/products-soap.xsd");
        } catch (Exception exception) {
            return new ValidationResult(false, List.of(messageOrFallback(exception, "XML validation failed")));
        }
    }

    private ProductXmlEntry toXmlEntry(ProductSummary summary) {
        ProductXmlEntry entry = new ProductXmlEntry();
        entry.setId(summary.id());
        entry.setName(summary.name());
        entry.setDescription(summary.description());
        entry.setPrice(summary.price());
        entry.setCurrency(summary.currency());
        entry.setCategory(summary.category());
        entry.setStock(summary.stock());
        entry.setImageUrl(summary.imageUrl());
        entry.setActive(summary.active());
        return entry;
    }

    private static String messageOrFallback(Exception exception, String fallback) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? fallback : message;
    }
}