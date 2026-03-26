package com.ecommerce.payment.dto;

import com.ecommerce.payment.entity.Payment;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

public class PaymentDto {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class CreatePaymentRequest {
        @NotNull private Long orderId;
        @NotNull private Long userId;
        @NotBlank private String orderNumber;
        @NotNull @DecimalMin("0.01") private BigDecimal amount;
        @Builder.Default private String currency = "USD";
        @NotNull private Payment.PaymentMethod paymentMethod;
        private String cardToken;    // tokenised card ref (Stripe-style)
        private String returnUrl;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class RefundRequest {
        @NotNull private Long paymentId;
        private String reason;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PaymentResponse {
        private Long id;
        private String paymentId;
        private Long orderId;
        private Long userId;
        private String orderNumber;
        private BigDecimal amount;
        private String currency;
        private Payment.PaymentStatus status;
        private Payment.PaymentMethod paymentMethod;
        private String transactionId;
        private String failureReason;
        private String createdAt;

        public static PaymentResponse from(Payment p) {
            return PaymentResponse.builder()
                    .id(p.getId()).paymentId(p.getPaymentId())
                    .orderId(p.getOrderId()).userId(p.getUserId())
                    .orderNumber(p.getOrderNumber()).amount(p.getAmount())
                    .currency(p.getCurrency()).status(p.getStatus())
                    .paymentMethod(p.getPaymentMethod()).transactionId(p.getTransactionId())
                    .failureReason(p.getFailureReason())
                    .createdAt(p.getCreatedAt() != null ? p.getCreatedAt().toString() : null)
                    .build();
        }
    }
}
