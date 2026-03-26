package com.ecommerce.product.controller;

import com.ecommerce.product.dto.ProductDto;
import com.ecommerce.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductDto.ProductResponse> create(@Valid @RequestBody ProductDto.CreateProductRequest req) {
        return ResponseEntity.ok(productService.createProduct(req));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto.ProductResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping
    public ResponseEntity<Page<ProductDto.ProductResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Long categoryId) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(sort));
        if (keyword != null && !keyword.isEmpty()) {
            return ResponseEntity.ok(productService.searchProducts(keyword, pageRequest));
        }
        if (minPrice != null || maxPrice != null || categoryId != null) {
            return ResponseEntity.ok(productService.filterProducts(minPrice, maxPrice, categoryId, pageRequest));
        }
        return ResponseEntity.ok(productService.getAllProducts(pageRequest));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDto.ProductResponse> update(@PathVariable Long id,
            @RequestBody ProductDto.UpdateProductRequest req) {
        return ResponseEntity.ok(productService.updateProduct(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/stock-check")
    public ResponseEntity<Boolean> checkStock(@PathVariable Long id,
            @RequestParam int quantity) {
        return ResponseEntity.ok(productService.checkStock(id, quantity));
    }

    @PutMapping("/{id}/reduce-stock")
    public ResponseEntity<Void> reduceStock(@PathVariable Long id,
            @RequestParam int quantity) {
        productService.reduceStock(id, quantity);
        return ResponseEntity.ok().build();
    }
}
