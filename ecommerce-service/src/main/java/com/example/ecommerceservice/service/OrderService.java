package com.example.ecommerceservice.service;

import com.example.ecommerceservice.dto.CreateOrderRequest;
import com.example.ecommerceservice.dto.OrderItemRequest;
import com.example.ecommerceservice.entity.Customer;
import com.example.ecommerceservice.entity.CustomerOrder;
import com.example.ecommerceservice.entity.OrderItem;
import com.example.ecommerceservice.entity.OrderStatus;
import com.example.ecommerceservice.entity.Product;
import com.example.ecommerceservice.exception.BadRequestException;
import com.example.ecommerceservice.exception.ResourceNotFoundException;
import com.example.ecommerceservice.repository.CustomerOrderRepository;
import com.example.ecommerceservice.repository.CustomerRepository;
import com.example.ecommerceservice.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    private final CustomerOrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public OrderService(CustomerOrderRepository orderRepository,
                        CustomerRepository customerRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    public List<CustomerOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    public CustomerOrder getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id " + id));
    }

    @Transactional
    public CustomerOrder createOrder(CreateOrderRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id " + request.customerId()));

        CustomerOrder order = new CustomerOrder();
        order.setCustomer(customer);

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItemRequest itemRequest : request.items()) {
            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + itemRequest.productId()));

            if (product.getStockQuantity() < itemRequest.quantity()) {
                throw new BadRequestException("Not enough stock for product " + product.getName());
            }

            product.setStockQuantity(product.getStockQuantity() - itemRequest.quantity());

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(itemRequest.quantity());
            item.setUnitPrice(product.getPrice());
            order.addItem(item);

            totalAmount = totalAmount.add(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.quantity())));
        }

        order.setTotalAmount(totalAmount);
        return orderRepository.save(order);
    }

    @Transactional
    public CustomerOrder updateStatus(Long id, OrderStatus status) {
        CustomerOrder order = getOrderById(id);
        order.setStatus(status);
        return orderRepository.save(order);
    }
}
