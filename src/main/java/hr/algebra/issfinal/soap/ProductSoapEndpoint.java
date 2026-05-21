package hr.algebra.issfinal.soap;

import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

@Endpoint
public class ProductSoapEndpoint {

    private final ProductXPathSearchService productXPathSearchService;

    public ProductSoapEndpoint(ProductXPathSearchService productXPathSearchService) {
        this.productXPathSearchService = productXPathSearchService;
    }

    @PayloadRoot(namespace = SoapNamespaces.NAMESPACE, localPart = "searchProductsRequest")
    @ResponsePayload
    public SoapSearchResponse searchProducts(@RequestPayload SoapSearchRequest request) {
        SoapSearchResponse response = new SoapSearchResponse();
        response.setProducts(productXPathSearchService.search(request.getTerm()));
        return response;
    }
}