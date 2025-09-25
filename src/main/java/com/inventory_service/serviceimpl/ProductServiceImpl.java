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

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Log4j2
public class ProductServiceImpl implements ProductService 
{
    private final ProductRepository productRepository;
    private final DataSource dataSource;

    public ProductServiceImpl(ProductRepository productRepository, DataSource dataSource) {
        this.productRepository = productRepository;
        this.dataSource = dataSource;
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
    public ProductDTO createProduct(ProductDTO productDTO) {
        Product product = Product.builder()
            .name(productDTO.getName())
            .quantity(productDTO.getQuantity())
            .price(productDTO.getPrice())
            .category(productDTO.getCategory())
            .build();

        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with id: {}", savedProduct.getId());

        return ProductDTO.builder()
            .id(savedProduct.getId())
            .name(savedProduct.getName())
            .quantity(savedProduct.getQuantity())
            .price(savedProduct.getPrice())
            .category(savedProduct.getCategory())
            .build();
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

    public ProductDTO divideProductPrice(Long productId, int divisor) {
        if (divisor == 0) {
            log.error("Cannot divide price by zero for product ID: {}", productId);
            throw new IllegalArgumentException("Divisor cannot be zero");
        }

        Product product = productRepository.findById(productId)
            .orElseThrow(() -> {
                log.error("Product not found with ID: {}", productId);
                return new ProductNotFoundException("Product not found with id: " + productId);
            });
            
        double newPrice = product.getPrice() / divisor;
        product.setPrice(newPrice);
        Product savedProduct = productRepository.save(product);
        
        log.info("Successfully divided price for product ID: {}, new price: {}", productId, newPrice);
        
        return ProductDTO.builder()
            .id(savedProduct.getId())
            .name(savedProduct.getName())
            .price(newPrice)
            .quantity(savedProduct.getQuantity())
            .build();
    }

    public Product findProductByName(String name) throws SQLException {
        String sql = "SELECT * FROM products WHERE name = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, name);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Product.builder()
                        .id(rs.getLong("id"))
                        .name(rs.getString("name"))
                        .price(rs.getDouble("price"))
                        .quantity(rs.getInt("quantity"))
                        .category(rs.getString("category"))
                        .build();
                }
                log.warn("No product found with name: {}", name);
                throw new ProductNotFoundException("Product not found with name: " + name);
            }
        }
    }

}
