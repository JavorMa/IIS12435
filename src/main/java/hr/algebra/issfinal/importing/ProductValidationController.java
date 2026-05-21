package hr.algebra.issfinal.importing;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products/validate")
public class ProductValidationController {

    private record ValidationResponse(
            boolean valid,
            String message,
            List<String> errors,
            java.util.List<?> products
    ) {
        private static ValidationResponse of(boolean valid, String message, List<String> errors, java.util.List<?> products) {
            return new ValidationResponse(valid, message, errors, products);
        }
    }

    private final ProductImportService productImportService;

    public ProductValidationController(ProductImportService productImportService) {
        this.productImportService = productImportService;
    }

    @PostMapping("/xml")
    public ResponseEntity<ValidationResponse> validateXml(@RequestBody String xmlContent) {
        var result = productImportService.validateXml(xmlContent);
        return response(result);
    }

    @PostMapping("/json")
    public ResponseEntity<ValidationResponse> validateJson(@RequestBody String jsonContent) {
        var result = productImportService.validateJson(jsonContent);
        return response(result);
    }

    private ResponseEntity<ValidationResponse> response(ProductImportService.ValidationOutcome result) {
        ValidationResponse body = ValidationResponse.of(result.valid(), result.message(), result.errors(), result.products());
        return result.valid()
                ? ResponseEntity.ok(body)
                : ResponseEntity.badRequest().body(body);
    }
}
