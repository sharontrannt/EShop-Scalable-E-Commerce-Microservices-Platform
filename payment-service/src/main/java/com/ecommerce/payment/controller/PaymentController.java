package com.ecommerce.payment.controller;

import com.ecommerce.payment.dto.PaymentDto;
import com.ecommerce.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/process")
    public ResponseEntity<PaymentDto.PaymentResponse> processPayment(
            @Valid @RequestBody PaymentDto.CreatePaymentRequest req) {
        return ResponseEntity.ok(paymentService.processPayment(req));
    }

    @PostMapping("/refund")
    public ResponseEntity<PaymentDto.PaymentResponse> refund(
            @Valid @RequestBody PaymentDto.RefundRequest req) {
        return ResponseEntity.ok(paymentService.refundPayment(req));
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentDto.PaymentResponse> getByPaymentId(@PathVariable String paymentId) {
        return ResponseEntity.ok(paymentService.getPaymentById(paymentId));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentDto.PaymentResponse> getByOrderId(@PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.getPaymentByOrderId(orderId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PaymentDto.PaymentResponse>> getByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(paymentService.getPaymentsByUser(userId));
    }

    @GetMapping
    public ResponseEntity<List<PaymentDto.PaymentResponse>> getAll() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }
}
