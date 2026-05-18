package com.example.ecommerceservice.service;

import com.example.ecommerceservice.entity.Customer;
import com.example.ecommerceservice.exception.BadRequestException;
import com.example.ecommerceservice.exception.ResourceNotFoundException;
import com.example.ecommerceservice.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id " + id));
    }

    public Customer createCustomer(Customer customer) {
        customer.setId(null);
        ensureEmailIsAvailable(customer.getEmail(), null);
        return customerRepository.save(customer);
    }

    public Customer updateCustomer(Long id, Customer customer) {
        Customer existingCustomer = getCustomerById(id);
        ensureEmailIsAvailable(customer.getEmail(), id);
        existingCustomer.setName(customer.getName());
        existingCustomer.setEmail(customer.getEmail());
        existingCustomer.setAddress(customer.getAddress());
        return customerRepository.save(existingCustomer);
    }

    public void deleteCustomer(Long id) {
        Customer customer = getCustomerById(id);
        customerRepository.delete(customer);
    }

    private void ensureEmailIsAvailable(String email, Long currentCustomerId) {
        customerRepository.findByEmail(email).ifPresent(customer -> {
            if (!customer.getId().equals(currentCustomerId)) {
                throw new BadRequestException("Customer email already exists: " + email);
            }
        });
    }
}
