package hr.algebra.issfinal.controller;

import hr.algebra.issfinal.dto.ProductRequest;
import hr.algebra.issfinal.dto.ProductSummary;
import hr.algebra.issfinal.service.DatabaseProductService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/custom/products")
public class CustomProductController {

    private final DatabaseProductService productQueryService;

    public CustomProductController(DatabaseProductService productQueryService) {
        this.productQueryService = productQueryService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('READ_ONLY', 'FULL_ACCESS')")
    public List<ProductSummary> getAllProducts() {
        return productQueryService.getAllProducts();
    }

    @GetMapping("/{productId}")
    @PreAuthorize("hasAnyRole('READ_ONLY', 'FULL_ACCESS')")
    public ProductSummary getProductById(@PathVariable String productId) {
        return productQueryService.getProductById(productId);
    }

    @PostMapping
    @PreAuthorize("hasRole('FULL_ACCESS')")
    public ProductSummary createProduct(@Valid @RequestBody ProductRequest request) {
        return productQueryService.createProduct(request);
    }

    @PutMapping("/{productId}")
    @PreAuthorize("hasRole('FULL_ACCESS')")
    public ProductSummary updateProduct(@PathVariable String productId, @Valid @RequestBody ProductRequest request) {
        return productQueryService.updateProduct(productId, request);
    }

    @DeleteMapping("/{productId}")
    @PreAuthorize("hasRole('FULL_ACCESS')")
    public void deleteProduct(@PathVariable String productId) {
        productQueryService.deleteProduct(productId);
    }
}