package com.monprojet.billingservice.feign;

import com.monprojet.billingservice.model.Customer;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.hateoas.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

//openfeign est un framework declaratif et lui comprend à travers les annotations
@FeignClient(name = "customer-service")
public interface CustomerServiceRestClient {
    @GetMapping("/customers/{id}")
    @CircuitBreaker(name="customer-service", fallbackMethod = "getDefaultCustomer")
    Customer findCustomerById(@PathVariable("id") Long id);

    @GetMapping("/customers")
    @CircuitBreaker(name = "customer-service", fallbackMethod = "getDefaultCustomers")
    PagedModel<Customer> getAllCustomers();

    default PagedModel<Customer> getDefaultCustomers(Exception exception) {
        exception.printStackTrace();
        // Construire un PagedModel vide (HATEOAS)
        PagedModel.PageMetadata metadata = new PagedModel.PageMetadata(0, 0, 0);
        return PagedModel.empty(metadata);
    }

    default Customer getDefaultCustomer(Long id, Exception exception){
        exception.printStackTrace();
        Customer customer = new Customer();
        customer.setId(id);
        customer.setName("default customer name");
        customer.setEmail("default@gmail.com");
        return customer;
    }

}
