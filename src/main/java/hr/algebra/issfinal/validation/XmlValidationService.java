package hr.algebra.issfinal.validation;

import hr.algebra.issfinal.config.AppProperties;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.SchemaFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class XmlValidationService {

    private final AppProperties appProperties;

    public XmlValidationService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    public ValidationResult validate(InputStream xmlInputStream, String schemaPath) {
        List<String> errors = new ArrayList<>();
        try {
            SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            try (InputStream schemaInputStream = new ClassPathResource(schemaPath).getInputStream()) {
                var schema = schemaFactory.newSchema(new StreamSource(schemaInputStream));
                var validator = schema.newValidator();
                validator.setErrorHandler(new CollectingErrorHandler(errors));
                validator.validate(new StreamSource(xmlInputStream));
            }
        } catch (Exception exception) {
            errors.add(messageOrFallback(exception, "XML validation failed"));
        }
        return new ValidationResult(errors.isEmpty(), errors);
    }

    public String generatedXmlPath() {
        return appProperties.getSoapGeneratedXml();
    }

    private static String messageOrFallback(Exception exception, String fallback) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? fallback : message;
    }
}