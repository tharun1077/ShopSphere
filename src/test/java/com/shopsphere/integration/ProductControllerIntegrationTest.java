
package com.shopsphere.integration;

import com.shopsphere.entity.Product;
import com.shopsphere.repository.ProductRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import static org.junit.jupiter.api.Assertions.assertFalse;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import org.springframework.http.MediaType;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void testGetAllProducts() throws Exception {

        // Arrange: Insert a product into the test database
        Product product = new Product(
                "MockMvc Laptop",
                "Created for controller integration testing",
                55000.0,
                10
        );

        productRepository.save(product);

        // Act: Send an HTTP GET request
        mockMvc.perform(get("/api/products"))

                // Assert: Verify the HTTP response
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name == 'MockMvc Laptop')]").isNotEmpty());
    }

        @Test
    void testUpdateAndDeleteNonExistingProduct() throws Exception {

        // Attempt to update a product that does not exist
        String updateJson = """
                {
                    "name": "Updated Laptop",
                    "description": "Updated description",
                    "price": 75000,
                    "stockQuantity": 10
                }
                """;

        mockMvc.perform(put("/api/products/999999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateJson))
                .andExpect(status().isNotFound());

        // Attempt to delete a product that does not exist
        mockMvc.perform(delete("/api/products/999999"))
                .andExpect(status().isNotFound());
    }


    @Test
    void testCreateProduct() throws Exception {

        String productJson = """
                {
                    "name": "Wireless Mouse",
                    "description": "Bluetooth wireless mouse",
                    "price": 1200.0,
                    "stockQuantity": 25
                }
                """;

        mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .post("/api/products")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(productJson)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Wireless Mouse"))
        .andExpect(jsonPath("$.price").value(1200.0))
        .andExpect(jsonPath("$.stockQuantity").value(25));
    }

    
    @Test
    void testGetProductById() throws Exception {

        // Arrange: Save a product
        Product product = new Product(
                "Gaming Keyboard",
                "Mechanical RGB keyboard",
                3500.0,
                15
        );

        Product savedProduct = productRepository.save(product);

        // Act and Assert
        mockMvc.perform(
                get("/api/products/" + savedProduct.getId())
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(savedProduct.getId()))
        .andExpect(jsonPath("$.name").value("Gaming Keyboard"))
        .andExpect(jsonPath("$.price").value(3500.0));
    }


    @Test
    void testUpdateProduct() throws Exception {

        // Arrange: Create an existing product
        Product product = new Product(
                "Old Laptop",
                "Old description",
                50000.0,
                5
        );

        Product savedProduct = productRepository.save(product);

        // Updated product details
        String updatedProductJson = """
                {
                    "name": "Updated Laptop",
                    "description": "Updated description",
                    "price": 65000.0,
                    "stockQuantity": 12
                }
                """;

        // Act: Send PUT request
        mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/products/" + savedProduct.getId())
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(updatedProductJson)
        )
        // Assert: Verify response
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Updated Laptop"))
        .andExpect(jsonPath("$.price").value(65000.0))
        .andExpect(jsonPath("$.stockQuantity").value(12));
    }


    @Test
    void testDeleteProduct() throws Exception {

        // Arrange: Save a product
        Product product = new Product(
                "Temporary Monitor",
                "Monitor created for delete testing",
                15000.0,
                7
        );

        Product savedProduct = productRepository.save(product);

        // Act: Send DELETE request
        mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete("/api/products/" + savedProduct.getId())
        )
        // Assert: Verify HTTP 204
        .andExpect(status().isNoContent());

        // Verify that the product no longer exists
        assertFalse(productRepository.existsById(savedProduct.getId()));
    }


    @Test
    void testProductPagination() throws Exception {
        
        productRepository.deleteAll();
        // Arrange: Insert three products
        productRepository.save(new Product(
                "Laptop", "Gaming laptop", 70000.0, 5));

        productRepository.save(new Product(
                "Mouse", "Wireless mouse", 1000.0, 20));

        productRepository.save(new Product(
                "Keyboard", "Mechanical keyboard", 3000.0, 10));

        // Act: Request first page with two products, sorted by price
        mockMvc.perform(
                get("/api/products/page")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sortBy", "price")
                        .param("direction", "asc")
        )
        // Assert: Verify response
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.length()").value(2))
        .andExpect(jsonPath("$.content[0].name").value("Mouse"))
        .andExpect(jsonPath("$.content[1].name").value("Keyboard"))
        .andExpect(jsonPath("$.totalElements").value(3));
    }


    @Test
    void testGetNonExistingProduct() throws Exception {

        mockMvc.perform(get("/api/products/999999"))
                .andExpect(status().isNotFound());
    }



    @Test
    void testCreateProductWithInvalidData() throws Exception {

        String invalidProductJson = """
                {
                    "name": "",
                    "description": "Invalid product",
                    "price": -100.0,
                    "stockQuantity": -5
                }
                """;

        mockMvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .post("/api/products")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(invalidProductJson)
        )
        .andExpect(status().isBadRequest());
    }



}
