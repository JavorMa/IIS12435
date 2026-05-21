package hr.algebra.issfinal.soap;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/soap/products")
public class SoapRestController {

    private final ProductXPathSearchService productXPathSearchService;

    public SoapRestController(ProductXPathSearchService productXPathSearchService) {
        this.productXPathSearchService = productXPathSearchService;
    }

    @GetMapping("/search")
    public List<SoapProductView> search(@RequestParam String term) {
        return productXPathSearchService.search(term);
    }
}