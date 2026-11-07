package com.monprojet.billingservice;

import com.monprojet.billingservice.entities.Bill;
import com.monprojet.billingservice.entities.ProductItem;
import com.monprojet.billingservice.feign.CustomerServiceRestClient;
import com.monprojet.billingservice.feign.InventoryServiceRestClient;
import com.monprojet.billingservice.model.Customer;
import com.monprojet.billingservice.model.Product;
import com.monprojet.billingservice.repository.BillRepository;
import com.monprojet.billingservice.repository.ProductItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import java.util.Collection;
import java.util.Date;
import java.util.Random;

@SpringBootApplication
@EnableFeignClients
public class BillingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BillingServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner commandLineRunner(BillRepository billRepository,
                                        ProductItemRepository productItemRepository,
                                        CustomerServiceRestClient customerRestClient,
                                        InventoryServiceRestClient productRestClient){

        return args -> {
            Collection<Customer> customers = customerRestClient.getAllCustomers().getContent();
            Collection<Product> products = productRestClient.getAllProducts().getContent();

            customers.forEach(customer -> {
                System.out.println(">>> customer.getId() = " + customer.getId());
                Bill bill = Bill.builder()
                        .billingDate(new Date())
                        .customerId(customer.getId())
                        .build();
                billRepository.save(bill);
                products.forEach(product -> {
                    System.out.println(">>> customer.getId() = " + customer.getId());
                    ProductItem productItem = ProductItem.builder()
                            .bill(bill)
                            .productId(product.getId())
                            .quantity(1+new Random().nextInt(10))
                            .unitPrice(product.getPrice())
                            .build();
                    productItemRepository.save(productItem);
                });
            });
        };
    }
}
