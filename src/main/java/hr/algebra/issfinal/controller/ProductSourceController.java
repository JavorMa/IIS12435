package hr.algebra.issfinal.controller;

import hr.algebra.issfinal.config.ProductSource;
import hr.algebra.issfinal.source.ProductSourceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/data-source")
public class ProductSourceController {

    private final ProductSourceService productSourceService;

    public ProductSourceController(ProductSourceService productSourceService) {
        this.productSourceService = productSourceService;
    }

    @GetMapping
    public Map<String, String> getCurrentSource() {
        return response(productSourceService.getCurrentSource());
    }

    @PutMapping("/{source}")
    public Map<String, String> setSource(@PathVariable ProductSource source) {
        productSourceService.setCurrentSource(source);
        return response(productSourceService.getCurrentSource());
    }

    private Map<String, String> response(ProductSource source) {
        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("source", source.name());
        payload.put("mode", source == ProductSource.PUBLIC ? "ONLINE" : "OFFLINE");
        return payload;
    }
}