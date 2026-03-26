package com.ecommerce.product.controller;

import com.ecommerce.product.dto.ProductDto;
import com.ecommerce.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductDto.CategoryResponse> create(
            @Valid @RequestBody ProductDto.CreateCategoryRequest req) {
        return ResponseEntity.ok(productService.createCategory(req));
    }

    @GetMapping
    public ResponseEntity<List<ProductDto.CategoryResponse>> getAll() {
        return ResponseEntity.ok(productService.getAllCategories());
    }

    @GetMapping("/{id}/products")
    public ResponseEntity<List<ProductDto.ProductResponse>> getProductsByCategory(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductsByCategory(id));
    }
}
