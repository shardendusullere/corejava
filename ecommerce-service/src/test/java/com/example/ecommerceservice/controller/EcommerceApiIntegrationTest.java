package com.example.ecommerceservice.controller;

import com.example.ecommerceservice.entity.Customer;
import com.example.ecommerceservice.entity.Product;
import com.example.ecommerceservice.repository.CustomerOrderRepository;
import com.example.ecommerceservice.repository.CustomerRepository;
import com.example.ecommerceservice.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EcommerceApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CustomerOrderRepository orderRepository;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        productRepository.deleteAll();
        customerRepository.deleteAll();
    }

    @Test
    void productCrudEndpointsWork() throws Exception {
        String createProductJson = """
                {
                  "name": "Smart Watch",
                  "description": "Fitness watch",
                  "price": 4999.00,
                  "stockQuantity": 20
                }
                """;

        long productId = productRepository.save(product("Mouse", "Wireless mouse", "1499.00", 10)).getId();

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Mouse")));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createProductJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Smart Watch")))
                .andExpect(jsonPath("$.stockQuantity", is(20)));

        mockMvc.perform(put("/api/products/{id}", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Updated Mouse",
                                  "description": "Updated wireless mouse",
                                  "price": 1799.00,
                                  "stockQuantity": 12
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Updated Mouse")))
                .andExpect(jsonPath("$.stockQuantity", is(12)));

        mockMvc.perform(delete("/api/products/{id}", productId))
                .andExpect(status().isNoContent());
    }

    @Test
    void productValidationReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "description": "",
                                  "price": 0,
                                  "stockQuantity": -1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Validation failed")));
    }

    @Test
    void customerCrudEndpointsWork() throws Exception {
        long customerId = customerRepository.save(customer("Priya", "priya@example.com", "Mumbai")).getId();

        mockMvc.perform(get("/api/customers/{id}", customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("priya@example.com")));

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Aarav",
                                  "email": "aarav@example.com",
                                  "address": "Bengaluru"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Aarav")));

        mockMvc.perform(put("/api/customers/{id}", customerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Priya Mehta",
                                  "email": "priya.mehta@example.com",
                                  "address": "Pune"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Priya Mehta")))
                .andExpect(jsonPath("$.address", is("Pune")));

        mockMvc.perform(delete("/api/customers/{id}", customerId))
                .andExpect(status().isNoContent());
    }

    @Test
    void duplicateCustomerEmailReturnsBadRequest() throws Exception {
        customerRepository.save(customer("Existing", "same@example.com", "Delhi"));

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "New",
                                  "email": "same@example.com",
                                  "address": "Chennai"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Customer email already exists: same@example.com")));
    }

    @Test
    void orderEndpointsCreateAndUpdateOrder() throws Exception {
        long customerId = customerRepository.save(customer("Buyer", "buyer@example.com", "Hyderabad")).getId();
        long productId = productRepository.save(product("Keyboard", "Mechanical keyboard", "3499.00", 5)).getId();

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": %d,
                                  "items": [
                                    {
                                      "productId": %d,
                                      "quantity": 2
                                    }
                                  ]
                                }
                                """.formatted(customerId, productId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("CREATED")))
                .andExpect(jsonPath("$.totalAmount", is(6998.00)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].quantity", is(2)));

        long orderId = orderRepository.findAll().get(0).getId();

        mockMvc.perform(patch("/api/orders/{id}/status", orderId)
                        .param("status", "PAID"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("PAID")));
    }

    @Test
    void orderWithInsufficientStockReturnsBadRequest() throws Exception {
        long customerId = customerRepository.save(customer("Buyer", "buyer@example.com", "Hyderabad")).getId();
        long productId = productRepository.save(product("Keyboard", "Mechanical keyboard", "3499.00", 1)).getId();

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": %d,
                                  "items": [
                                    {
                                      "productId": %d,
                                      "quantity": 2
                                    }
                                  ]
                                }
                                """.formatted(customerId, productId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Not enough stock for product Keyboard")));
    }

    @Test
    void missingResourceReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/products/{id}", 999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("Product not found with id 999")));
    }

    private Product product(String name, String description, String price, int stockQuantity) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setStockQuantity(stockQuantity);
        return product;
    }

    private Customer customer(String name, String email, String address) {
        Customer customer = new Customer();
        customer.setName(name);
        customer.setEmail(email);
        customer.setAddress(address);
        return customer;
    }
}
