package com.ecommerce.payment.service;

import com.ecommerce.payment.dto.PaymentDto;
import com.ecommerce.payment.entity.Payment;
import com.ecommerce.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    @Transactional
    public PaymentDto.PaymentResponse processPayment(PaymentDto.CreatePaymentRequest req) {
        // Check for existing payment for this order
        paymentRepository.findByOrderId(req.getOrderId()).ifPresent(p -> {
            if (p.getStatus() == Payment.PaymentStatus.COMPLETED)
                throw new RuntimeException("Order already paid");
        });

        String paymentId = "PAY-" + UUID.randomUUID().toString().toUpperCase().replace("-", "").substring(0, 16);

        Payment payment = Payment.builder()
                .paymentId(paymentId)
                .orderId(req.getOrderId())
                .userId(req.getUserId())
                .orderNumber(req.getOrderNumber())
                .amount(req.getAmount())
                .currency(req.getCurrency())
                .paymentMethod(req.getPaymentMethod())
                .status(Payment.PaymentStatus.PROCESSING)
                .build();

        payment = paymentRepository.save(payment);

        // Simulate gateway call
        boolean success = simulateGateway(req);

        if (success) {
            payment.setStatus(Payment.PaymentStatus.COMPLETED);
            payment.setTransactionId("TXN-" + UUID.randomUUID().toString().toUpperCase().substring(0, 12));
            log.info("Payment {} completed for order {}", paymentId, req.getOrderId());
        } else {
            payment.setStatus(Payment.PaymentStatus.FAILED);
            payment.setFailureReason("Payment gateway declined the transaction");
            log.warn("Payment {} failed for order {}", paymentId, req.getOrderId());
        }

        return PaymentDto.PaymentResponse.from(paymentRepository.save(payment));
    }

    @Transactional
    public PaymentDto.PaymentResponse refundPayment(PaymentDto.RefundRequest req) {
        Payment payment = paymentRepository.findById(req.getPaymentId())
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (payment.getStatus() != Payment.PaymentStatus.COMPLETED)
            throw new RuntimeException("Only completed payments can be refunded");

        payment.setStatus(Payment.PaymentStatus.REFUNDED);
        log.info("Refund processed for payment {}", payment.getPaymentId());
        return PaymentDto.PaymentResponse.from(paymentRepository.save(payment));
    }

    public PaymentDto.PaymentResponse getPaymentById(String paymentId) {
        return PaymentDto.PaymentResponse.from(
                paymentRepository.findByPaymentId(paymentId)
                        .orElseThrow(() -> new RuntimeException("Payment not found")));
    }

    public PaymentDto.PaymentResponse getPaymentByOrderId(Long orderId) {
        return PaymentDto.PaymentResponse.from(
                paymentRepository.findByOrderId(orderId)
                        .orElseThrow(() -> new RuntimeException("Payment not found for order")));
    }

    public List<PaymentDto.PaymentResponse> getPaymentsByUser(Long userId) {
        return paymentRepository.findByUserId(userId).stream()
                .map(PaymentDto.PaymentResponse::from).collect(Collectors.toList());
    }

    public List<PaymentDto.PaymentResponse> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(PaymentDto.PaymentResponse::from).collect(Collectors.toList());
    }

    // Simulate a payment gateway — COD always succeeds; cards succeed 95% of the time
    private boolean simulateGateway(PaymentDto.CreatePaymentRequest req) {
        if (req.getPaymentMethod() == Payment.PaymentMethod.COD) return true;
        return Math.random() > 0.05;
    }
}
