
package com.shopsphere.service;

import com.shopsphere.entity.Product;
import com.shopsphere.repository.ProductRepository;
import com.shopsphere.dto.ProductResponseDto;
import com.shopsphere.exception.ProductNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.shopsphere.dto.ProductRequestDto;
import com.shopsphere.dto.ProductResponseDto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.junit.jupiter.api.Assertions.assertEquals;



@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
        void testProductsWithDescendingPagination() {

        Product product = new Product(
                "Laptop",
                "Gaming laptop",
                85000.0,
                5
        );

        when(productRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(product)));

        Page<ProductResponseDto> result =
                productService.getProductsWithPagination(
                        0, 5, "price", "desc"
                );

        assertEquals(1, result.getContent().size());

        verify(productRepository).findAll(
                PageRequest.of(
                        0,
                        5,
                        Sort.by("price").descending()
                )
        );
        }

    @Test
    void testGetProductById() {

        // Arrange
        Long productId = 1L;

        Product product = new Product(
                "Laptop",
                "Gaming Laptop",
                75000.0,
                10
        );

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));

        // Act
        ProductResponseDto result =
                productService.getProductById(productId);

        // Assert
        assertNotNull(result);
        assertEquals("Laptop", result.getName());
        assertEquals("Gaming Laptop", result.getDescription());
        assertEquals(75000.0, result.getPrice());
        assertEquals(10, result.getStockQuantity());

        verify(productRepository, times(1))
                .findById(productId);
    }


    @Test
    void testGetProductByIdWhenProductDoesNotExist() {

        // Arrange
        Long productId = 999L;

        when(productRepository.findById(productId))
                .thenReturn(Optional.empty());

        // Act and Assert
        ProductNotFoundException exception =
                assertThrows(
                        ProductNotFoundException.class,
                        () -> productService.getProductById(productId)
                );

        assertEquals(
                "Product not found with ID: 999",
                exception.getMessage()
        );

        verify(productRepository, times(1))
                .findById(productId);
    }


    @Test
    void testSaveProduct() {

        // Arrange
        ProductRequestDto dto = new ProductRequestDto();

        dto.setName("Keyboard");
        dto.setDescription("Mechanical Keyboard");
        dto.setPrice(2500.0);
        dto.setStockQuantity(20);

        Product savedProduct = new Product(
                "Keyboard",
                "Mechanical Keyboard",
                2500.0,
                20
        );

        when(productRepository.save(any(Product.class)))
                .thenReturn(savedProduct);

        // Act
        ProductResponseDto result = productService.saveProduct(dto);

        // Assert
        assertNotNull(result);
        assertEquals("Keyboard", result.getName());
        assertEquals("Mechanical Keyboard", result.getDescription());
        assertEquals(2500.0, result.getPrice());
        assertEquals(20, result.getStockQuantity());

        verify(productRepository, times(1))
                .save(any(Product.class));
    }


    @Test
    void testUpdateProduct() {

        // Arrange
        Long productId = 1L;

        Product existingProduct = new Product(
                "Old Keyboard",
                "Basic Keyboard",
                1000.0,
                5
        );

        ProductRequestDto dto = new ProductRequestDto();
        dto.setName("Gaming Keyboard");
        dto.setDescription("RGB Mechanical Keyboard");
        dto.setPrice(3000.0);
        dto.setStockQuantity(15);

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(existingProduct));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ProductResponseDto result =
                productService.updateProduct(productId, dto);

        // Assert
        assertNotNull(result);
        assertEquals("Gaming Keyboard", result.getName());
        assertEquals("RGB Mechanical Keyboard", result.getDescription());
        assertEquals(3000.0, result.getPrice());
        assertEquals(15, result.getStockQuantity());

        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, times(1)).save(any(Product.class));
    }


    @Test
    void testDeleteProduct() {

        // Arrange
        Long productId = 1L;

        Product product = new Product(
                "Mouse",
                "Wireless Mouse",
                800.0,
                10
        );

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));

        // Act
        productService.deleteProduct(productId);

        // Assert
        verify(productRepository, times(1)).findById(productId);

        verify(productRepository, times(1)).delete(product);
    }

    @Test
    void testDeleteProductWhenProductDoesNotExist() {

        // Arrange
        Long productId = 999L;

        when(productRepository.findById(productId))
                .thenReturn(Optional.empty());

        // Act and Assert
        ProductNotFoundException exception = assertThrows(
                ProductNotFoundException.class,
                () -> productService.deleteProduct(productId)
        );

        assertEquals(
                "Product not found with ID: 999",
                exception.getMessage()
        );

        verify(productRepository, times(1)).findById(productId);

        verify(productRepository, never()).delete(any(Product.class));
    }

    @Test
    void testGetAllProducts() {

        // Arrange
        Product product1 = new Product(
                "Laptop",
                "Gaming Laptop",
                75000.0,
                10
        );

        Product product2 = new Product(
                "Mouse",
                "Wireless Mouse",
                800.0,
                20
        );

        when(productRepository.findAll())
                .thenReturn(List.of(product1, product2));

        // Act
        List<ProductResponseDto> result =
                productService.getAllProducts();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());

        assertEquals("Laptop", result.get(0).getName());
        assertEquals("Mouse", result.get(1).getName());

        verify(productRepository, times(1)).findAll();
    }


    @Test
    void testGetProductsWithPagination() {

        // Arrange
        Product product1 = new Product(
                "Laptop",
                "Gaming Laptop",
                75000.0,
                10
        );

        Product product2 = new Product(
                "Mouse",
                "Wireless Mouse",
                800.0,
                20
        );

        Pageable pageable = PageRequest.of(
                0,
                5,
                Sort.by("name").ascending()
        );

        Page<Product> productPage = new PageImpl<>(
                List.of(product1, product2),
                pageable,
                2
        );

        when(productRepository.findAll(any(Pageable.class)))
                .thenReturn(productPage);

        // Act
        Page<ProductResponseDto> result =
                productService.getProductsWithPagination(
                        0, 5, "name", "asc"
                );

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertEquals("Laptop", result.getContent().get(0).getName());
        assertEquals("Mouse", result.getContent().get(1).getName());

        verify(productRepository, times(1))
                .findAll(any(Pageable.class));
    }

    @Test
        void testSaveProductEntity() {

        Product product = new Product(
                "Test Laptop",
                "Laptop for unit testing",
                50000.0,
                5
        );

        when(productRepository.save(product)).thenReturn(product);

        Product result = productService.saveProduct(product);

        assertSame(product, result);

        verify(productRepository, times(1)).save(product);
        }


}
