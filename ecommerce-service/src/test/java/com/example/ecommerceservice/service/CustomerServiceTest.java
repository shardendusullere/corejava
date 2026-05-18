package com.example.ecommerceservice.service;

import com.example.ecommerceservice.entity.Customer;
import com.example.ecommerceservice.exception.BadRequestException;
import com.example.ecommerceservice.exception.ResourceNotFoundException;
import com.example.ecommerceservice.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void createCustomerRejectsDuplicateEmail() {
        Customer existingCustomer = customer(1L, "Existing", "same@example.com", "Old address");
        Customer newCustomer = customer(null, "New", "same@example.com", "New address");

        when(customerRepository.findByEmail("same@example.com")).thenReturn(Optional.of(existingCustomer));

        assertThatThrownBy(() -> customerService.createCustomer(newCustomer))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Customer email already exists: same@example.com");
    }

    @Test
    void updateCustomerAllowsSameCustomerEmail() {
        Customer existingCustomer = customer(1L, "Old", "old@example.com", "Old address");
        Customer update = customer(null, "Updated", "old@example.com", "Updated address");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(existingCustomer));
        when(customerRepository.findByEmail("old@example.com")).thenReturn(Optional.of(existingCustomer));
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Customer updatedCustomer = customerService.updateCustomer(1L, update);

        assertThat(updatedCustomer.getName()).isEqualTo("Updated");
        assertThat(updatedCustomer.getEmail()).isEqualTo("old@example.com");
        assertThat(updatedCustomer.getAddress()).isEqualTo("Updated address");
        verify(customerRepository).save(existingCustomer);
    }

    @Test
    void getCustomerByIdThrowsWhenCustomerDoesNotExist() {
        when(customerRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getCustomerById(404L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Customer not found with id 404");
    }

    private Customer customer(Long id, String name, String email, String address) {
        Customer customer = new Customer();
        customer.setId(id);
        customer.setName(name);
        customer.setEmail(email);
        customer.setAddress(address);
        return customer;
    }
}
