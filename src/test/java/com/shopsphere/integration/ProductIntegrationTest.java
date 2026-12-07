
package com.shopsphere.integration;

import com.shopsphere.entity.Product;
import com.shopsphere.repository.ProductRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class ProductIntegrationTest {

    @Autowired
    private ProductRepository productRepository;

    @Test
    void testSaveAndRetrieveProduct() {

        // Arrange
        Product product = new Product(
                "Integration Laptop",
                "Laptop created during integration testing",
                65000.0,
                8
        );

        // Act
        Product savedProduct = productRepository.save(product);

        Product retrievedProduct = productRepository
                .findById(savedProduct.getId())
                .orElseThrow();

        // Assert
        assertNotNull(savedProduct.getId());
        assertEquals("Integration Laptop", retrievedProduct.getName());
        assertEquals(65000.0, retrievedProduct.getPrice());
        assertEquals(8, retrievedProduct.getStockQuantity());
    }
}
