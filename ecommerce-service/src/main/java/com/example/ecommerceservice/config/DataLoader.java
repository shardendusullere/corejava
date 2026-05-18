package com.example.ecommerceservice.config;

import com.example.ecommerceservice.entity.Customer;
import com.example.ecommerceservice.entity.Product;
import com.example.ecommerceservice.repository.CustomerRepository;
import com.example.ecommerceservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataLoader implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    public DataLoader(ProductRepository productRepository, CustomerRepository customerRepository) {
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    public void run(String... args) {
        if (productRepository.count() == 0) {
            productRepository.save(product("Laptop", "14 inch business laptop", "69999.00", 10));
            productRepository.save(product("Wireless Mouse", "Ergonomic Bluetooth mouse", "1499.00", 50));
            productRepository.save(product("Keyboard", "Mechanical keyboard", "3499.00", 25));
        }

        if (customerRepository.count() == 0) {
            for (int i = 1; i <= 100; i++) {
                Customer customer = new Customer();
                customer.setName("Customer " + i);
                customer.setEmail("customer" + i + "@example.com");
                customer.setAddress("Address " + i + ", India");
                customerRepository.save(customer);
            }
        }
    }

    private Product product(String name, String description, String price, int stockQuantity) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setStockQuantity(stockQuantity);
        return product;
    }
}
