package com.example.ecommerceservice.config;

import com.example.ecommerceservice.entity.Customer;
import com.example.ecommerceservice.repository.CustomerRepository;
import com.example.ecommerceservice.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DataLoaderTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Test
    void runSeedsOneHundredCustomersWhenCustomerTableIsEmpty() {
        DataLoader dataLoader = new DataLoader(productRepository, customerRepository);
        ArgumentCaptor<Customer> customerCaptor = ArgumentCaptor.forClass(Customer.class);

        when(productRepository.count()).thenReturn(1L);
        when(customerRepository.count()).thenReturn(0L);

        dataLoader.run();

        verify(customerRepository, times(100)).save(customerCaptor.capture());
        List<Customer> customers = customerCaptor.getAllValues();
        assertThat(customers).hasSize(100);
        assertThat(customers.get(0).getName()).isEqualTo("Customer 1");
        assertThat(customers.get(0).getEmail()).isEqualTo("customer1@example.com");
        assertThat(customers.get(99).getName()).isEqualTo("Customer 100");
        assertThat(customers.get(99).getEmail()).isEqualTo("customer100@example.com");
    }

    @Test
    void runSeedsDefaultProductsWhenProductTableIsEmpty() {
        DataLoader dataLoader = new DataLoader(productRepository, customerRepository);

        when(productRepository.count()).thenReturn(0L);
        when(customerRepository.count()).thenReturn(1L);

        dataLoader.run();

        verify(productRepository, times(3)).save(any());
    }
}
