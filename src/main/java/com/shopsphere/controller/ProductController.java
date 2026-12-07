
package com.shopsphere.controller;

import com.shopsphere.entity.Product;
import com.shopsphere.service.ProductService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.shopsphere.exception.ProductNotFoundException;

import jakarta.validation.Valid;

import com.shopsphere.dto.ProductRequestDto;

import com.shopsphere.dto.ProductResponseDto;

import org.springframework.http.ResponseEntity;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Get all products
    
    @GetMapping
    public List<ProductResponseDto> getAllProducts() {
        return productService.getAllProducts();
    }

    // Create a new product
    
    
    @PostMapping
    public ProductResponseDto createProduct(
            @Valid @RequestBody ProductRequestDto dto) {

        return productService.saveProduct(dto);
    }


    @GetMapping("/{id}")
        public ProductResponseDto getProductById(@PathVariable Long id) {
            return productService.getProductById(id);
    }




    
    @PutMapping("/{id}")
    public ProductResponseDto updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequestDto dto) {

        return productService.updateProduct(id, dto);
    }


   
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {

        productService.deleteProduct(id);

        return ResponseEntity.noContent().build();
    }


    @GetMapping("/page")
    public Page<ProductResponseDto> getProductsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return productService.getProductsWithPagination(
                page, size, sortBy, direction
        );
    }




}
