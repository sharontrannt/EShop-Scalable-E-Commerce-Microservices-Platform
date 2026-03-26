package com.ecommerce.order.dto;

import com.ecommerce.order.entity.Order;
import com.ecommerce.order.entity.OrderItem;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class OrderDto {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class OrderItemRequest {
        @NotNull private Long productId;
        @NotBlank private String productName;
        private String productImageUrl;
        @NotNull @DecimalMin("0.0") private BigDecimal price;
        @NotNull @Min(1) private Integer quantity;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class CreateOrderRequest {
        @NotNull private Long userId;
        @NotEmpty private List<OrderItemRequest> items;
        @NotBlank private String shippingAddress;
        private String paymentMethod;
        private String notes;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class UpdateStatusRequest {
        @NotNull private Order.OrderStatus status;
        private String paymentId;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class OrderItemResponse {
        private Long id;
        private Long productId;
        private String productName;
        private String productImageUrl;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subtotal;

        public static OrderItemResponse from(OrderItem i) {
            return OrderItemResponse.builder()
                    .id(i.getId()).productId(i.getProductId())
                    .productName(i.getProductName()).productImageUrl(i.getProductImageUrl())
                    .price(i.getPrice()).quantity(i.getQuantity()).subtotal(i.getSubtotal())
                    .build();
        }
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class OrderResponse {
        private Long id;
        private String orderNumber;
        private Long userId;
        private List<OrderItemResponse> items;
        private Order.OrderStatus status;
        private BigDecimal totalAmount;
        private String shippingAddress;
        private String paymentMethod;
        private String paymentId;
        private String notes;
        private String createdAt;

        public static OrderResponse from(Order o) {
            return OrderResponse.builder()
                    .id(o.getId()).orderNumber(o.getOrderNumber()).userId(o.getUserId())
                    .items(o.getItems().stream().map(OrderItemResponse::from).collect(Collectors.toList()))
                    .status(o.getStatus()).totalAmount(o.getTotalAmount())
                    .shippingAddress(o.getShippingAddress()).paymentMethod(o.getPaymentMethod())
                    .paymentId(o.getPaymentId()).notes(o.getNotes())
                    .createdAt(o.getCreatedAt() != null ? o.getCreatedAt().toString() : null)
                    .build();
        }
    }
}
