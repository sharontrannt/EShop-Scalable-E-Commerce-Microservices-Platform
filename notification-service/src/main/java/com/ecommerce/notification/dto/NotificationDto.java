package com.ecommerce.notification.dto;

import com.ecommerce.notification.entity.Notification;
import jakarta.validation.constraints.NotNull;
import lombok.*;

public class NotificationDto {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class SendNotificationRequest {
        @NotNull private Long userId;
        private String email;
        private String phone;
        @NotNull private Notification.NotificationType type;
        @Builder.Default private Notification.NotificationChannel channel = Notification.NotificationChannel.EMAIL;
        private String subject;
        private String message;
        private String referenceId;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class NotificationResponse {
        private Long id;
        private Long userId;
        private String email;
        private Notification.NotificationType type;
        private Notification.NotificationChannel channel;
        private String subject;
        private String message;
        private Notification.NotificationStatus status;
        private String referenceId;
        private String createdAt;
        private String sentAt;

        public static NotificationResponse from(Notification n) {
            return NotificationResponse.builder()
                    .id(n.getId()).userId(n.getUserId()).email(n.getEmail())
                    .type(n.getType()).channel(n.getChannel())
                    .subject(n.getSubject()).message(n.getMessage())
                    .status(n.getStatus()).referenceId(n.getReferenceId())
                    .createdAt(n.getCreatedAt() != null ? n.getCreatedAt().toString() : null)
                    .sentAt(n.getSentAt() != null ? n.getSentAt().toString() : null)
                    .build();
        }
    }
}
