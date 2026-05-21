package hr.algebra.issfinal.importing;

import hr.algebra.issfinal.dto.ProductRequest;
import hr.algebra.issfinal.dto.ProductSummary;
import hr.algebra.issfinal.service.DatabaseProductService;
import hr.algebra.issfinal.validation.JsonValidationService;
import hr.algebra.issfinal.validation.ValidationResult;
import hr.algebra.issfinal.validation.XmlValidationService;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import javax.xml.XMLConstants;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ProductImportService {

    public record ValidationOutcome(
            boolean valid,
            String message,
            List<String> errors,
            List<Map<String, Object>> products
    ) {
    }

    private static final String XML_SCHEMA_PATH = "schemas/product-import.xsd";
    private static final String JSON_SCHEMA_PATH = "schemas/product-import.schema.json";
    private static final String PARSE_FAILURE_FALLBACK = "Parse failure";
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {};

    private final JsonValidationService jsonValidationService;
    private final XmlValidationService xmlValidationService;
    private final DatabaseProductService productQueryService;
    private final ObjectMapper objectMapper;
    private final ProductPayloadParser productPayloadParser;

    public ProductImportService(JsonValidationService jsonValidationService,
                                XmlValidationService xmlValidationService,
                                DatabaseProductService productQueryService,
                                ObjectMapper objectMapper) {
        this.jsonValidationService = jsonValidationService;
        this.xmlValidationService = xmlValidationService;
        this.productQueryService = productQueryService;
        this.objectMapper = objectMapper;
        this.productPayloadParser = new ProductPayloadParser(objectMapper);
    }

    public ProductSummary importProduct(MultipartFile xmlFile, MultipartFile jsonFile) {
        ValidationResult xmlValidation = validate(xmlFile, XML_SCHEMA_PATH, true);
        ValidationResult jsonValidation = validate(jsonFile, JSON_SCHEMA_PATH, false);

        List<String> errors = new ArrayList<>();
        errors.addAll(xmlValidation.errors());
        errors.addAll(jsonValidation.errors());
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", errors));
        }

        try {
            ProductRequest xmlRequest = productPayloadParser.parseXml(new String(xmlFile.getBytes(), StandardCharsets.UTF_8));
            ProductRequest jsonRequest = productPayloadParser.parseJson(jsonFile.getInputStream());

            productQueryService.createProduct(xmlRequest);
            return productQueryService.createProduct(jsonRequest);
        } catch (Exception exception) {
            throw new IllegalArgumentException("Failed to parse product payload: " + messageOrFallback(exception, PARSE_FAILURE_FALLBACK), exception);
        }
    }

    private ValidationResult validate(MultipartFile file, String schemaPath, boolean xml) {
        try (InputStream inputStream = file.getInputStream()) {
            return xml
                    ? xmlValidationService.validate(inputStream, schemaPath)
                    : jsonValidationService.validate(inputStream, schemaPath);
        } catch (Exception exception) {
            return new ValidationResult(false, List.of(messageOrFallback(exception, "Validation input could not be read")));
        }
    }

    public ValidationOutcome validateXml(String xmlContent) {
        InputStream inputStream = new ByteArrayInputStream(xmlContent.getBytes(StandardCharsets.UTF_8));
        ValidationResult result = xmlValidationService.validate(inputStream, XML_SCHEMA_PATH);
        if (!result.valid()) {
            return new ValidationOutcome(false, "XML is invalid", normalizeErrors(result.errors(), "XML validation failed"), List.of());
        }
        try {
            ProductRequest request = productPayloadParser.parseXml(xmlContent);
            List<Map<String, Object>> products = List.of(objectMapper.convertValue(request, MAP_TYPE));
            return new ValidationOutcome(true, "XML is valid", List.of(), products);
        } catch (Exception exception) {
            return new ValidationOutcome(false, "XML payload could not be parsed", List.of(messageOrFallback(exception, "XML payload could not be parsed")), List.of());
        }
    }

    public ValidationOutcome validateJson(String jsonContent) {
        InputStream inputStream = new ByteArrayInputStream(jsonContent.getBytes(StandardCharsets.UTF_8));
        ValidationResult result = jsonValidationService.validate(inputStream, JSON_SCHEMA_PATH);
        if (!result.valid()) {
            return new ValidationOutcome(false, "JSON is invalid", normalizeErrors(result.errors(), "JSON validation failed"), List.of());
        }
        try {
            var request = productPayloadParser.parseJson(jsonContent);
            List<Map<String, Object>> products = List.of(objectMapper.convertValue(request, MAP_TYPE));
            return new ValidationOutcome(true, "JSON is valid", List.of(), products);
        } catch (Exception exception) {
            return new ValidationOutcome(false, "JSON payload could not be parsed", List.of(messageOrFallback(exception, "JSON payload could not be parsed")), List.of());
        }
    }

    public ProductSummary importFromXml(String xmlContent) {
        InputStream inputStream = new ByteArrayInputStream(xmlContent.getBytes(StandardCharsets.UTF_8));
        ValidationResult result = xmlValidationService.validate(inputStream, XML_SCHEMA_PATH);
        if (!result.valid()) {
            throw new IllegalArgumentException("XML validation failed: " + String.join("; ", normalizeErrors(result.errors(), "XML validation failed")));
        }

        ProductRequest request = productPayloadParser.parseXml(xmlContent);
        return productQueryService.createProduct(request);
    }

    public ProductSummary importFromJson(String jsonContent) {
        InputStream inputStream = new ByteArrayInputStream(jsonContent.getBytes(StandardCharsets.UTF_8));
        ValidationResult result = jsonValidationService.validate(inputStream, JSON_SCHEMA_PATH);
        if (!result.valid()) {
            throw new IllegalArgumentException("JSON validation failed: " + String.join("; ", normalizeErrors(result.errors(), "JSON validation failed")));
        }

        try {
            ProductRequest request = productPayloadParser.parseJson(jsonContent);
            return productQueryService.createProduct(request);
        } catch (Exception exception) {
            throw new IllegalArgumentException("Failed to parse JSON product: " + messageOrFallback(exception, PARSE_FAILURE_FALLBACK), exception);
        }
    }

    private static final class ProductPayloadParser {
        private final ObjectMapper objectMapper;

        private ProductPayloadParser(ObjectMapper objectMapper) {
            this.objectMapper = objectMapper;
        }

        private ProductRequest parseJson(InputStream jsonInputStream) {
            try {
                return objectMapper.readValue(jsonInputStream, ProductRequest.class);
            } catch (Exception exception) {
                throw new IllegalArgumentException("Failed to parse JSON product: " + messageOrFallback(exception, PARSE_FAILURE_FALLBACK), exception);
            }
        }

        private ProductRequest parseJson(String jsonContent) {
            try {
                return objectMapper.readValue(jsonContent, ProductRequest.class);
            } catch (Exception exception) {
                throw new IllegalArgumentException("JSON validation payload could not be parsed: " + messageOrFallback(exception, PARSE_FAILURE_FALLBACK), exception);
            }
        }

        private ProductRequest parseXml(String xmlContent) {
            try {
                var factory = javax.xml.parsers.DocumentBuilderFactory.newInstance();
                factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
                factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
                factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
                factory.setXIncludeAware(false);
                factory.setExpandEntityReferences(false);

                org.w3c.dom.Document document;
                try (ByteArrayInputStream inputStream = new ByteArrayInputStream(xmlContent.getBytes(StandardCharsets.UTF_8))) {
                    document = factory.newDocumentBuilder().parse(inputStream);
                }

                org.w3c.dom.Element root = document.getDocumentElement();
                return new ProductRequest(
                        text(root, "name").orElse(null),
                        text(root, "description").orElse(null),
                        new java.math.BigDecimal(text(root, "price").orElse(null)),
                        text(root, "currency").orElse(null),
                        text(root, "category").orElse(null),
                        integer(root, "stock").orElse(null),
                        text(root, "imageUrl").orElse(null),
                        booleanValue(root, "active").orElse(false),
                        Map.of()
                );
            } catch (Exception exception) {
                throw new IllegalArgumentException("Failed to parse XML product: " + messageOrFallback(exception, PARSE_FAILURE_FALLBACK), exception);
            }
        }

        private Optional<String> text(org.w3c.dom.Element root, String tagName) {
            org.w3c.dom.NodeList nodes = root.getElementsByTagName(tagName);
            if (nodes.getLength() == 0 || nodes.item(0) == null) {
                return Optional.empty();
            }
            String value = nodes.item(0).getTextContent();
            return Optional.ofNullable(value)
                    .map(String::trim)
                    .filter(text -> !text.isBlank());
        }

        private Optional<Integer> integer(org.w3c.dom.Element root, String tagName) {
            return text(root, tagName).map(Integer::valueOf);
        }

        private Optional<Boolean> booleanValue(org.w3c.dom.Element root, String tagName) {
            return text(root, tagName).map(Boolean::parseBoolean);
        }
    }

    private static List<String> normalizeErrors(List<String> errors, String fallback) {
        List<String> normalized = errors == null
                ? List.of()
                : errors.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(message -> !message.isBlank())
                .distinct()
                .toList();

        return normalized.isEmpty() ? List.of(fallback) : normalized;
    }

    private static String messageOrFallback(Exception exception, String fallback) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? fallback : message;
    }
}