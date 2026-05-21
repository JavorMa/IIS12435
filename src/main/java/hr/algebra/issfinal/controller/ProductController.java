package hr.algebra.issfinal.controller;

import hr.algebra.issfinal.dto.ProductSummary;
import hr.algebra.issfinal.service.FirebaseProductQueryService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Validated
@RequestMapping("/api/v1/products")
public class ProductController {

    private final FirebaseProductQueryService productQueryService;

    public ProductController(FirebaseProductQueryService productQueryService) {
        this.productQueryService = productQueryService;
    }

    @GetMapping
    public List<ProductSummary> getAllProducts() {
        return productQueryService.getAllProducts();
    }

    @GetMapping("/{productId}")
    public ProductSummary getProductById(@PathVariable String productId) {
        return productQueryService.getProductById(productId);
    }

    @PostMapping
    @PreAuthorize("hasRole('FULL_ACCESS')")
    public ProductSummary createProduct(@Valid @RequestBody hr.algebra.issfinal.dto.ProductRequest request) {
        return productQueryService.createProduct(request);
    }

    @PutMapping("/{productId}")
    @PreAuthorize("hasRole('FULL_ACCESS')")
    public ProductSummary updateProduct(@PathVariable String productId, @Valid @RequestBody hr.algebra.issfinal.dto.ProductRequest request) {
        return productQueryService.updateProduct(productId, request);
    }

    @DeleteMapping("/{productId}")
    @PreAuthorize("hasRole('FULL_ACCESS')")
    public void deleteProduct(@PathVariable String productId) {
        productQueryService.deleteProduct(productId);
    }

    @GetMapping("/search")
    public List<ProductSummary> searchProducts(@RequestParam @NotBlank String query) {
        return productQueryService.searchProducts(query);
    }
}