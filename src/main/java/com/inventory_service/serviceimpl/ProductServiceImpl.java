package com.inventory_service.serviceimpl;

import com.inventory_service.dto.ProductDTO;
import com.inventory_service.entity.Product;
import com.inventory_service.exception.ProductNotFoundException;
import com.inventory_service.repository.ProductRepository;
import com.inventory_service.service.ProductService;
import com.inventory_service.service.ProductSearchContext;
import com.inventory_service.service.SearchByCategoryStrategy;
import com.inventory_service.service.SearchByNameStrategy;

import lombok.extern.log4j.Log4j2;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Log4j2
public class ProductServiceImpl implements ProductService 
{
    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public ProductDTO getProductById(Long id) {
        Optional<Product> product = productRepository.findById(id);
        if (product.isPresent()) 
        {
            log.info("Found the product with id: {}", id);
            Product p = product.get();
            ProductDTO dto = ProductDTO.builder()
                .id(p.getId())
                .name(p.getName())
                .quantity(p.getQuantity())
                .price(p.getPrice())
                .build();
            return dto;
        }
        log.info("Product Not found with id: {}", id);
        throw new ProductNotFoundException("Product not found with id: " + id);
    }

    @Override
    public List<ProductDTO> searchProductsByName(String name) {
        ProductSearchContext context = new ProductSearchContext();
        context.setStrategy(new SearchByNameStrategy());
        return context.executeSearch(productRepository, name);
    }

    @Override
    public List<ProductDTO> searchProductsByCategory(String category) {
        ProductSearchContext context = new ProductSearchContext();
        context.setStrategy(new SearchByCategoryStrategy());
        return context.executeSearch(productRepository, category);
    }

    private void solve()
    {
        System.out.println("Hello");
        System.out.println("This is new code");
    }
}
