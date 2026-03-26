package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductDto;
import com.ecommerce.product.entity.Category;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductDto.ProductResponse createProduct(ProductDto.CreateProductRequest req) {
        Category category = req.getCategoryId() != null
                ? categoryRepository.findById(req.getCategoryId()).orElse(null) : null;
        Product product = Product.builder()
                .name(req.getName())
                .description(req.getDescription())
                .price(req.getPrice())
                .stock(req.getStock())
                .imageUrl(req.getImageUrl())
                .sku(req.getSku())
                .category(category)
                .build();
        return ProductDto.ProductResponse.from(productRepository.save(product));
    }

    public ProductDto.ProductResponse getProductById(Long id) {
        return ProductDto.ProductResponse.from(
                productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found")));
    }

    public Page<ProductDto.ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findByActiveTrue(pageable).map(ProductDto.ProductResponse::from);
    }

    public Page<ProductDto.ProductResponse> searchProducts(String keyword, Pageable pageable) {
        return productRepository.findByNameContainingIgnoreCaseAndActiveTrue(keyword, pageable)
                .map(ProductDto.ProductResponse::from);
    }

    public Page<ProductDto.ProductResponse> filterProducts(BigDecimal minPrice, BigDecimal maxPrice,
                                                            Long categoryId, Pageable pageable) {
        return productRepository.findWithFilters(minPrice, maxPrice, categoryId, pageable)
                .map(ProductDto.ProductResponse::from);
    }

    public ProductDto.ProductResponse updateProduct(Long id, ProductDto.UpdateProductRequest req) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        if (req.getName() != null) product.setName(req.getName());
        if (req.getDescription() != null) product.setDescription(req.getDescription());
        if (req.getPrice() != null) product.setPrice(req.getPrice());
        if (req.getStock() != null) product.setStock(req.getStock());
        if (req.getImageUrl() != null) product.setImageUrl(req.getImageUrl());
        if (req.getSku() != null) product.setSku(req.getSku());
        if (req.getActive() != null) product.setActive(req.getActive());
        if (req.getCategoryId() != null) {
            product.setCategory(categoryRepository.findById(req.getCategoryId()).orElse(null));
        }
        return ProductDto.ProductResponse.from(productRepository.save(product));
    }

    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setActive(false);
        productRepository.save(product);
    }

    public ProductDto.CategoryResponse createCategory(ProductDto.CreateCategoryRequest req) {
        if (categoryRepository.existsByName(req.getName()))
            throw new RuntimeException("Category already exists");
        Category cat = Category.builder()
                .name(req.getName())
                .description(req.getDescription())
                .imageUrl(req.getImageUrl())
                .build();
        return ProductDto.CategoryResponse.from(categoryRepository.save(cat));
    }

    public List<ProductDto.CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(ProductDto.CategoryResponse::from)
                .collect(Collectors.toList());
    }

    public List<ProductDto.ProductResponse> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId).stream()
                .map(ProductDto.ProductResponse::from)
                .collect(Collectors.toList());
    }

    // Used by Cart/Order services for stock validation
    public boolean checkStock(Long productId, int quantity) {
        return productRepository.findById(productId)
                .map(p -> p.getStock() >= quantity)
                .orElse(false);
    }

    public void reduceStock(Long productId, int quantity) {
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        if (p.getStock() < quantity) throw new RuntimeException("Insufficient stock");
        p.setStock(p.getStock() - quantity);
        productRepository.save(p);
    }
}
