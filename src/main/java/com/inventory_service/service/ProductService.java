package com.inventory_service.service;

import com.inventory_service.dto.ProductDTO;

import java.util.List;

public interface ProductService {
    ProductDTO getProductById(Long id);
    List<ProductDTO> searchProductsByName(String name);
    List<ProductDTO> searchProductsByCategory(String category);
    ProductDTO createProduct(ProductDTO productDTO);
}
