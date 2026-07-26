package com.example.productService.dto;

import com.example.productService.entity.Product;

public class ProductResponse {
    private Long id;
    private String name;
    private Double price;

    public static ProductResponse from(Product product) {
        ProductResponse dto = new ProductResponse();
        dto.id = product.getId();
        dto.name = product.getName();
        dto.price = product.getPrice();
        return dto;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Double getPrice() { return price; }
}
