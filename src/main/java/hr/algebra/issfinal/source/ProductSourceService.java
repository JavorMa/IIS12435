package hr.algebra.issfinal.source;

import hr.algebra.issfinal.config.AppProperties;
import hr.algebra.issfinal.config.ProductSource;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicReference;

@Service
public class ProductSourceService {

    private final AtomicReference<ProductSource> currentSource;

    public ProductSourceService(AppProperties appProperties) {
        this.currentSource = new AtomicReference<>(appProperties.getProductSource());
    }

    public ProductSource getCurrentSource() {
        return currentSource.get();
    }

    public void setCurrentSource(ProductSource productSource) {
        currentSource.set(productSource == null ? ProductSource.CUSTOM : productSource);
    }
}