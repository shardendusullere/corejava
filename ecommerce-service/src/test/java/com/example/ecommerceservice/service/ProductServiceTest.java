package com.example.ecommerceservice.service;

import com.example.ecommerceservice.entity.Product;
import com.example.ecommerceservice.exception.ResourceNotFoundException;
import com.example.ecommerceservice.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void createProductClearsIncomingIdAndSavesProduct() {
        Product product = product("Phone", "Android phone", "19999.00", 12);
        product.setId(99L);

        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product createdProduct = productService.createProduct(product);

        assertThat(createdProduct.getId()).isNull();
        verify(productRepository).save(product);
    }

    @Test
    void getProductByIdThrowsWhenProductDoesNotExist() {
        when(productRepository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductById(10L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Product not found with id 10");
    }

    @Test
    void updateProductCopiesEditableFields() {
        Product existingProduct = product("Keyboard", "Old", "1000.00", 4);
        existingProduct.setId(1L);
        Product update = product("Mechanical Keyboard", "New", "3499.00", 8);

        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product updatedProduct = productService.updateProduct(1L, update);

        assertThat(updatedProduct.getName()).isEqualTo("Mechanical Keyboard");
        assertThat(updatedProduct.getDescription()).isEqualTo("New");
        assertThat(updatedProduct.getPrice()).isEqualByComparingTo("3499.00");
        assertThat(updatedProduct.getStockQuantity()).isEqualTo(8);
        verify(productRepository).save(existingProduct);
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
