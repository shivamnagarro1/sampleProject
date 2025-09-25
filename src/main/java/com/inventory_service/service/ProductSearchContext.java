package com.inventory_service.service;

import com.inventory_service.dto.ProductDTO;
import com.inventory_service.repository.ProductRepository;
import java.util.List;

public class ProductSearchContext {
    
    private ProductSearchStrategy strategy;

    public void setStrategy(ProductSearchStrategy strategy) {
        this.strategy = strategy;
    }

    public List<ProductDTO> executeSearch(ProductRepository productRepository, String value) {
        return strategy.search(productRepository, value);
    }
}
