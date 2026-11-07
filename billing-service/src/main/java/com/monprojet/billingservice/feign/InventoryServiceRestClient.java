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

    // dans Product.java
    public static Product defaultProduct(String id) {
        Product p = new Product();
        p.setId(id);
        p.setName("default product name");
        p.setPrice(0.0);
        p.setQuantity(0);
        return p;
    }

    @GetMapping("/products")
    PagedModel<Product> getAllProducts();
}
