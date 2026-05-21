package hr.algebra.issfinal.graphql;

import hr.algebra.issfinal.dto.ProductRequest;
import hr.algebra.issfinal.dto.ProductSummary;
import hr.algebra.issfinal.service.DatabaseProductService;
import hr.algebra.issfinal.service.ProductQueryService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class ProductGraphQlController {

    private final ProductQueryService productQueryService;
    private final DatabaseProductService databaseProductService;

    public ProductGraphQlController(ProductQueryService productQueryService,
                                    DatabaseProductService databaseProductService) {
        this.productQueryService = productQueryService;
        this.databaseProductService = databaseProductService;
    }

    @QueryMapping
    public List<ProductSummary> products() {
        return productQueryService.getAllProducts();
    }

    @QueryMapping
    public ProductSummary productById(@Argument String id) {
        return productQueryService.getProductById(id);
    }

    @QueryMapping
    public List<ProductSummary> searchProducts(@Argument String query) {
        return productQueryService.searchProducts(query);
    }

    @MutationMapping
    public ProductSummary createProduct(@Argument ProductRequest input) {
        return databaseProductService.createProduct(input);
    }

    @MutationMapping
    public ProductSummary updateProduct(@Argument String id, @Argument ProductRequest input) {
        return databaseProductService.updateProduct(id, input);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument String id) {
        databaseProductService.deleteProduct(id);
        return Boolean.TRUE;
    }
}