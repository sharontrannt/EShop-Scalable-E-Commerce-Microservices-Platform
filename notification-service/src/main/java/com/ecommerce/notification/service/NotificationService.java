package com.ecommerce.notification.service;

import com.ecommerce.notification.dto.NotificationDto;
import com.ecommerce.notification.entity.Notification;
import com.ecommerce.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final JavaMailSender mailSender;

    private static final Map<Notification.NotificationType, String> DEFAULT_SUBJECTS = Map.of(
            Notification.NotificationType.ORDER_PLACED,    "Order Placed Successfully",
            Notification.NotificationType.ORDER_CONFIRMED, "Your Order Has Been Confirmed",
            Notification.NotificationType.ORDER_SHIPPED,   "Your Order Is On Its Way",
            Notification.NotificationType.ORDER_DELIVERED, "Your Order Has Been Delivered",
            Notification.NotificationType.ORDER_CANCELLED, "Your Order Has Been Cancelled",
            Notification.NotificationType.PAYMENT_SUCCESS, "Payment Successful",
            Notification.NotificationType.PAYMENT_FAILED,  "Payment Failed",
            Notification.NotificationType.WELCOME,         "Welcome to EShop!",
            Notification.NotificationType.PASSWORD_RESET,  "Password Reset Request"
    );

    public NotificationDto.NotificationResponse sendNotification(NotificationDto.SendNotificationRequest req) {
        String subject = req.getSubject() != null ? req.getSubject()
                : DEFAULT_SUBJECTS.getOrDefault(req.getType(), "Notification");
        String message = req.getMessage() != null ? req.getMessage()
                : buildDefaultMessage(req.getType(), req.getReferenceId());

        Notification notification = Notification.builder()
                .userId(req.getUserId()).email(req.getEmail()).phone(req.getPhone())
                .type(req.getType()).channel(req.getChannel())
                .subject(subject).message(message)
                .referenceId(req.getReferenceId())
                .build();

        try {
            if (req.getChannel() == Notification.NotificationChannel.EMAIL && req.getEmail() != null) {
                sendEmail(req.getEmail(), subject, message);
            } else {
                // SMS / PUSH: log only (integrate Twilio/FCM here)
                log.info("[{}] To userId={} msg='{}'", req.getChannel(), req.getUserId(), message);
            }
            notification.setStatus(Notification.NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
        } catch (Exception e) {
            log.error("Failed to send notification: {}", e.getMessage());
            notification.setStatus(Notification.NotificationStatus.FAILED);
            notification.setErrorMessage(e.getMessage());
        }

        return NotificationDto.NotificationResponse.from(notificationRepository.save(notification));
    }

    private void sendEmail(String to, String subject, String body) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(to);
        msg.setSubject(subject);
        msg.setText(body);
        mailSender.send(msg);
        log.info("Email sent to {}", to);
    }

    private String buildDefaultMessage(Notification.NotificationType type, String refId) {
        return switch (type) {
            case ORDER_PLACED    -> "Your order #" + refId + " has been placed. Thank you for shopping with us!";
            case ORDER_CONFIRMED -> "Your order #" + refId + " is confirmed and is being prepared.";
            case ORDER_SHIPPED   -> "Great news! Your order #" + refId + " has been shipped.";
            case ORDER_DELIVERED -> "Your order #" + refId + " has been delivered. Enjoy your purchase!";
            case ORDER_CANCELLED -> "Your order #" + refId + " has been cancelled.";
            case PAYMENT_SUCCESS -> "Payment for order #" + refId + " was successful.";
            case PAYMENT_FAILED  -> "Payment for order #" + refId + " failed. Please try again.";
            case WELCOME         -> "Welcome to EShop! Your account has been created successfully.";
            case PASSWORD_RESET  -> "A password reset was requested for your account. Ref: " + refId;
        };
    }

    public List<NotificationDto.NotificationResponse> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(NotificationDto.NotificationResponse::from).collect(Collectors.toList());
    }

    public List<NotificationDto.NotificationResponse> getAllNotifications() {
        return notificationRepository.findAll().stream()
                .map(NotificationDto.NotificationResponse::from).collect(Collectors.toList());
    }
}
