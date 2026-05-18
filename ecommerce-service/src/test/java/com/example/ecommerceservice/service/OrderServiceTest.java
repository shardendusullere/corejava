package com.example.ecommerceservice.service;

import com.example.ecommerceservice.dto.CreateOrderRequest;
import com.example.ecommerceservice.dto.OrderItemRequest;
import com.example.ecommerceservice.entity.Customer;
import com.example.ecommerceservice.entity.CustomerOrder;
import com.example.ecommerceservice.entity.OrderStatus;
import com.example.ecommerceservice.entity.Product;
import com.example.ecommerceservice.exception.BadRequestException;
import com.example.ecommerceservice.exception.ResourceNotFoundException;
import com.example.ecommerceservice.repository.CustomerOrderRepository;
import com.example.ecommerceservice.repository.CustomerRepository;
import com.example.ecommerceservice.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private CustomerOrderRepository orderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrderCalculatesTotalAndReducesStock() {
        Customer customer = customer(1L);
        Product laptop = product(10L, "Laptop", "69999.00", 5);
        Product mouse = product(11L, "Mouse", "1499.00", 10);
        CreateOrderRequest request = new CreateOrderRequest(1L, List.of(
                new OrderItemRequest(10L, 1),
                new OrderItemRequest(11L, 2)
        ));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(10L)).thenReturn(Optional.of(laptop));
        when(productRepository.findById(11L)).thenReturn(Optional.of(mouse));
        when(orderRepository.save(any(CustomerOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CustomerOrder order = orderService.createOrder(request);

        assertThat(order.getCustomer()).isSameAs(customer);
        assertThat(order.getItems()).hasSize(2);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("72997.00");
        assertThat(laptop.getStockQuantity()).isEqualTo(4);
        assertThat(mouse.getStockQuantity()).isEqualTo(8);
        verify(orderRepository).save(order);
    }

    @Test
    void createOrderRejectsMissingCustomer() {
        CreateOrderRequest request = new CreateOrderRequest(99L, List.of(new OrderItemRequest(10L, 1)));

        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Customer not found with id 99");
    }

    @Test
    void createOrderRejectsInsufficientStock() {
        Customer customer = customer(1L);
        Product product = product(10L, "Mouse", "1499.00", 1);
        CreateOrderRequest request = new CreateOrderRequest(1L, List.of(new OrderItemRequest(10L, 2)));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Not enough stock for product Mouse");
    }

    @Test
    void updateStatusChangesOrderStatus() {
        CustomerOrder order = new CustomerOrder();
        order.setId(5L);

        when(orderRepository.findById(5L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(CustomerOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CustomerOrder updatedOrder = orderService.updateStatus(5L, OrderStatus.PAID);

        assertThat(updatedOrder.getStatus()).isEqualTo(OrderStatus.PAID);
        verify(orderRepository).save(order);
    }

    private Customer customer(Long id) {
        Customer customer = new Customer();
        customer.setId(id);
        customer.setName("Customer");
        customer.setEmail("customer@example.com");
        customer.setAddress("Address");
        return customer;
    }

    private Product product(Long id, String name, String price, int stockQuantity) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setDescription(name + " description");
        product.setPrice(new BigDecimal(price));
        product.setStockQuantity(stockQuantity);
        return product;
    }
}
