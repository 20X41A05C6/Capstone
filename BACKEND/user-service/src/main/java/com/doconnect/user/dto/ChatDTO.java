package com.doconnect.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDateTime;

// DTO class containing request and response models for chat operations
public class ChatDTO {

    // Request DTO for sending a chat message
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SendMessageRequest {

        // ID of the user receiving the message
        @NotNull(message = "Receiver ID is required")
        private Long receiverId;

        // Content of the message
        @NotBlank(message = "Message content is required")
        private String content;
    }

    // Response DTO containing chat message details
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MessageResponse {

        // Unique identifier of the message
        private Long id;

        // Content of the message
        private String content;

        // ID of the sender
        private Long senderId;

        // Username of the sender
        private String senderUsername;

        // ID of the receiver
        private Long receiverId;

        // Username of the receiver
        private String receiverUsername;

        // Indicates whether the message has been read
        private boolean read;

        // Timestamp when the message was sent
        private LocalDateTime sentAt;
    }
}