package hr.algebra.issfinal.importing;

import hr.algebra.issfinal.dto.ProductSummary;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/products/import")
public class ProductImportController {

    private final ProductImportService productImportService;

    public ProductImportController(ProductImportService productImportService) {
        this.productImportService = productImportService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductSummary importProduct(@RequestParam @NotNull MultipartFile xmlFile,
                                        @RequestParam @NotNull MultipartFile jsonFile) {
        return productImportService.importProduct(xmlFile, jsonFile);
    }

    @PostMapping(value = "/xml", consumes = {MediaType.APPLICATION_XML_VALUE, MediaType.TEXT_XML_VALUE})
    public ProductSummary importFromXml(@org.springframework.web.bind.annotation.RequestBody String xmlContent) throws Exception {
        return productImportService.importFromXml(xmlContent);
    }

    @PostMapping(value = "/json", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ProductSummary importFromJson(@org.springframework.web.bind.annotation.RequestBody String jsonContent) throws Exception {
        return productImportService.importFromJson(jsonContent);
    }
}