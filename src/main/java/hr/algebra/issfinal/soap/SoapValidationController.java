package hr.algebra.issfinal.soap;

import hr.algebra.issfinal.validation.ValidationResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;

@RestController
@RequestMapping("/api/soap/products")
public class SoapValidationController {

    private final ProductXmlService productXmlService;

    public SoapValidationController(ProductXmlService productXmlService) {
        this.productXmlService = productXmlService;
    }

    @GetMapping("/validation")
    public ValidationResult validateGeneratedXml() {
        return productXmlService.validateGeneratedXml();
    }
}