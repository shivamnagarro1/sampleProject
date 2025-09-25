package com.inventory_service.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductDTO {
    private Long id;
    private String name;
    private int quantity;
    private double price;
    private String category;
}
