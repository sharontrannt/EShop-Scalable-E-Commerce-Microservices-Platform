package com.ecommerce.notification.controller;

import com.ecommerce.notification.dto.NotificationDto;
import com.ecommerce.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/send")
    public ResponseEntity<NotificationDto.NotificationResponse> send(
            @Valid @RequestBody NotificationDto.SendNotificationRequest req) {
        return ResponseEntity.ok(notificationService.sendNotification(req));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<NotificationDto.NotificationResponse>> getUserNotifications(
            @PathVariable Long userId) {
        return ResponseEntity.ok(notificationService.getUserNotifications(userId));
    }

    @GetMapping
    public ResponseEntity<List<NotificationDto.NotificationResponse>> getAll() {
        return ResponseEntity.ok(notificationService.getAllNotifications());
    }
}
