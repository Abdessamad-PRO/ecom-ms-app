package com.monprojet.billingservice.feign;


import com.monprojet.billingservice.model.Product;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.hateoas.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "inventory-service")
public interface InventoryServiceRestClient {
    @GetMapping("/products/{id}")
    Product getProductById(@PathVariable("id") String id);
    @GetMapping("/products")
    PagedModel<Product> getAllProducts();
}
