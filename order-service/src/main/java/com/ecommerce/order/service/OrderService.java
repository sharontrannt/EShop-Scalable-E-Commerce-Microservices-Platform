package com.ecommerce.order.service;

import com.ecommerce.order.dto.OrderDto;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.entity.OrderItem;
import com.ecommerce.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    @Transactional
    public OrderDto.OrderResponse createOrder(OrderDto.CreateOrderRequest req) {
        String orderNumber = "ORD-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        BigDecimal total = req.getItems().stream()
                .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = Order.builder()
                .orderNumber(orderNumber)
                .userId(req.getUserId())
                .totalAmount(total)
                .shippingAddress(req.getShippingAddress())
                .paymentMethod(req.getPaymentMethod())
                .notes(req.getNotes())
                .build();

        List<OrderItem> items = req.getItems().stream().map(i -> OrderItem.builder()
                .order(order)
                .productId(i.getProductId())
                .productName(i.getProductName())
                .productImageUrl(i.getProductImageUrl())
                .price(i.getPrice())
                .quantity(i.getQuantity())
                .build()).collect(Collectors.toList());

        order.setItems(items);
        return OrderDto.OrderResponse.from(orderRepository.save(order));
    }

    public OrderDto.OrderResponse getOrderById(Long id) {
        return OrderDto.OrderResponse.from(
                orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Order not found")));
    }

    public OrderDto.OrderResponse getOrderByNumber(String orderNumber) {
        return OrderDto.OrderResponse.from(
                orderRepository.findByOrderNumber(orderNumber)
                        .orElseThrow(() -> new RuntimeException("Order not found")));
    }

    public List<OrderDto.OrderResponse> getOrdersByUser(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(OrderDto.OrderResponse::from).collect(Collectors.toList());
    }

    public List<OrderDto.OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(OrderDto.OrderResponse::from).collect(Collectors.toList());
    }

    @Transactional
    public OrderDto.OrderResponse updateStatus(Long id, OrderDto.UpdateStatusRequest req) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(req.getStatus());
        if (req.getPaymentId() != null) order.setPaymentId(req.getPaymentId());
        return OrderDto.OrderResponse.from(orderRepository.save(order));
    }

    @Transactional
    public OrderDto.OrderResponse cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if (order.getStatus() == Order.OrderStatus.SHIPPED || order.getStatus() == Order.OrderStatus.DELIVERED)
            throw new RuntimeException("Cannot cancel a shipped or delivered order");
        order.setStatus(Order.OrderStatus.CANCELLED);
        return OrderDto.OrderResponse.from(orderRepository.save(order));
    }
}
