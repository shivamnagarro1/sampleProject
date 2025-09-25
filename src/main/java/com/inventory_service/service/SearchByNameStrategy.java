package com.inventory_service.service;

import com.inventory_service.dto.ProductDTO;
import com.inventory_service.repository.ProductRepository;
import java.util.List;
import java.util.stream.Collectors;

public class SearchByNameStrategy implements ProductSearchStrategy {
    @Override
    public List<ProductDTO> search(ProductRepository productRepository, String name) {
        return productRepository.findByNameContainingIgnoreCase(name)
            .stream()
            .map(p -> ProductDTO.builder()
                .id(p.getId())
                .name(p.getName())
                .quantity(p.getQuantity())
                .price(p.getPrice())
                .category(p.getCategory())
                .build())
            .collect(Collectors.toList());
    }
}
