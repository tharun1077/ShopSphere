package com.shopsphere.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductFunctionalTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testCompleteProductWorkflow() throws Exception {

        // 1. Create product
        String productJson = """
                {
                    "name": "Gaming Laptop",
                    "description": "High performance laptop",
                    "price": 85000,
                    "stockQuantity": 10
                }
                """;

        String response = mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(productJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gaming Laptop"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        // 2. Extract generated product ID
        com.fasterxml.jackson.databind.JsonNode product =
                new com.fasterxml.jackson.databind.ObjectMapper()
                        .readTree(response);

        long productId = product.get("id").asLong();

        // 3. Retrieve product
        mockMvc.perform(get("/api/products/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gaming Laptop"));

        // 4. Update product
        String updatedJson = """
                {
                    "name": "Gaming Laptop Pro",
                    "description": "Updated gaming laptop",
                    "price": 95000,
                    "stockQuantity": 15
                }
                """;

        mockMvc.perform(put("/api/products/" + productId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updatedJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gaming Laptop Pro"));

        // 5. Delete product
        mockMvc.perform(delete("/api/products/" + productId))
                .andExpect(status().isNoContent());

        // 6. Verify deletion
        mockMvc.perform(get("/api/products/" + productId))
                .andExpect(status().isNotFound());
    }
}