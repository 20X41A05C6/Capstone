package com.doconnect.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.time.LocalDateTime;

// DTO class containing request and response models for comment operations
public class CommentDTO {

    // Request DTO for creating a new comment
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRequest {

        // Content of the comment
        @NotBlank(message = "Comment content is required")
        private String content;
    }

    // Response DTO containing comment details
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CommentResponse {

        // Unique identifier of the comment
        private Long id;

        // Content of the comment
        private String content;

        // ID of the associated answer
        private Long answerId;

        // ID of the user who posted the comment
        private Long userId;

        // Username of the comment author
        private String username;

        // Timestamp when the comment was created
        private LocalDateTime createdAt;
    }
}