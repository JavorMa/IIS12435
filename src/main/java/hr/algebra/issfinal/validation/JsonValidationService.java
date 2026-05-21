package hr.algebra.issfinal.validation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;
import java.util.Set;

@Service
public class JsonValidationService {

    private final ObjectMapper objectMapper;

    public JsonValidationService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ValidationResult validate(InputStream jsonInputStream, String schemaPath) {
        try {
            JsonNode jsonNode = objectMapper.readTree(jsonInputStream);
            JsonSchemaFactory schemaFactory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
            JsonSchema schema;
            try (InputStream schemaInputStream = new ClassPathResource(schemaPath).getInputStream()) {
                schema = schemaFactory.getSchema(schemaInputStream);
            }
            Set<com.networknt.schema.ValidationMessage> validationMessages = schema.validate(jsonNode);
            List<String> errors = validationMessages.stream().map(com.networknt.schema.ValidationMessage::getMessage).toList();
            return new ValidationResult(errors.isEmpty(), errors);
        } catch (Exception exception) {
            return new ValidationResult(false, List.of(messageOrFallback(exception, "JSON validation failed")));
        }
    }

    private static String messageOrFallback(Exception exception, String fallback) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? fallback : message;
    }
}