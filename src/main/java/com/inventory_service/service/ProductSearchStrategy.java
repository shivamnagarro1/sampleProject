package com.inventory_service.service;

import com.inventory_service.dto.ProductDTO;
import com.inventory_service.repository.ProductRepository;
import java.util.List;

public interface ProductSearchStrategy {
    List<ProductDTO> search(ProductRepository productRepository, String value);
}
