package com.monprojet.billingservice.feign;


import com.monprojet.billingservice.model.Product;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.apache.catalina.authenticator.SavedRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.hateoas.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "inventory-service")
public interface InventoryServiceRestClient {
    @GetMapping("/products/{id}")
    @CircuitBreaker(name="inv-service",fallbackMethod = "getDefaultProduct")
    Product getProductById(@PathVariable("id") String id);

    default Product getDefaultProduct(String id, Exception e) {
        e.printStackTrace();
        Product product = new Product();
        product.setId(id);
        product.setName("default product name");
        product.setPrice(0.0);
        product.setQuantity(0);
        return product;
    }

    @GetMapping("/products")
    PagedModel<Product> getAllProducts();
}
