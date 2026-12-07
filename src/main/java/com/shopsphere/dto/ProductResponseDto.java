
package com.shopsphere.dto;

public class ProductResponseDto {

    private Long id;
    private String name;
    private String description;
    private double price;
    private int stockQuantity;

    public ProductResponseDto() {
    }

    public ProductResponseDto(Long id, String name,
                              String description,
                              double price, int stockQuantity) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }
}
