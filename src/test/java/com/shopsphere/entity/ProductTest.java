package com.shopsphere.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProductTest {

    @Test
    void testSetProductId() {

        Product product = new Product();

        product.setId(101L);

        assertEquals(101L, product.getId());
    }
}