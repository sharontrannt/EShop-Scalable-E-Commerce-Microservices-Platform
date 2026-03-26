package com.ecommerce.cart.dto;

import com.ecommerce.cart.entity.Cart;
import com.ecommerce.cart.entity.CartItem;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class CartDto {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AddItemRequest {
        @NotNull private Long productId;
        @NotBlank private String productName;
        private String productImageUrl;
        @NotNull @DecimalMin("0.0") private BigDecimal price;
        @NotNull @Min(1) private Integer quantity;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class UpdateItemRequest {
        @NotNull @Min(0) private Integer quantity;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class CartItemResponse {
        private Long id;
        private Long productId;
        private String productName;
        private String productImageUrl;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subtotal;

        public static CartItemResponse from(CartItem i) {
            return CartItemResponse.builder()
                    .id(i.getId())
                    .productId(i.getProductId())
                    .productName(i.getProductName())
                    .productImageUrl(i.getProductImageUrl())
                    .price(i.getPrice())
                    .quantity(i.getQuantity())
                    .subtotal(i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                    .build();
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class CartResponse {
        private Long id;
        private Long userId;
        private List<CartItemResponse> items;
        private BigDecimal totalPrice;
        private int totalItems;

        public static CartResponse from(Cart cart) {
            List<CartItemResponse> items = cart.getItems().stream()
                    .map(CartItemResponse::from).collect(Collectors.toList());
            return CartResponse.builder()
                    .id(cart.getId())
                    .userId(cart.getUserId())
                    .items(items)
                    .totalPrice(cart.getTotalPrice())
                    .totalItems(items.stream().mapToInt(CartItemResponse::getQuantity).sum())
                    .build();
        }
    }
}
