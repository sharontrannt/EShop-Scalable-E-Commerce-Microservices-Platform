package com.ecommerce.product.dto;

import com.ecommerce.product.entity.Category;
import com.ecommerce.product.entity.Product;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

public class ProductDto {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class CreateProductRequest {
        @NotBlank private String name;
        private String description;
        @NotNull @DecimalMin("0.0") private BigDecimal price;
        @NotNull @Min(0) private Integer stock;
        private String imageUrl;
        private String sku;
        private Long categoryId;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class UpdateProductRequest {
        private String name;
        private String description;
        @DecimalMin("0.0") private BigDecimal price;
        @Min(0) private Integer stock;
        private String imageUrl;
        private String sku;
        private Long categoryId;
        private Boolean active;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ProductResponse {
        private Long id;
        private String name;
        private String description;
        private BigDecimal price;
        private Integer stock;
        private String imageUrl;
        private String sku;
        private CategoryResponse category;
        private boolean active;
        private String createdAt;

        public static ProductResponse from(Product p) {
            return ProductResponse.builder()
                    .id(p.getId())
                    .name(p.getName())
                    .description(p.getDescription())
                    .price(p.getPrice())
                    .stock(p.getStock())
                    .imageUrl(p.getImageUrl())
                    .sku(p.getSku())
                    .category(p.getCategory() != null ? CategoryResponse.from(p.getCategory()) : null)
                    .active(p.isActive())
                    .createdAt(p.getCreatedAt() != null ? p.getCreatedAt().toString() : null)
                    .build();
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class CategoryResponse {
        private Long id;
        private String name;
        private String description;
        private String imageUrl;

        public static CategoryResponse from(Category c) {
            return CategoryResponse.builder()
                    .id(c.getId())
                    .name(c.getName())
                    .description(c.getDescription())
                    .imageUrl(c.getImageUrl())
                    .build();
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class CreateCategoryRequest {
        @NotBlank private String name;
        private String description;
        private String imageUrl;
    }
}
