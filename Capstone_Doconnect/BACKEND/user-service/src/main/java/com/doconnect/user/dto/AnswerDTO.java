package com.doconnect.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

// DTO class containing request and response models for answer operations
public class AnswerDTO {

    // Request DTO for creating a new answer
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRequest {

        // Content of the answer
        @NotBlank(message = "Answer content is required")
        private String content;
    }

    // Response DTO containing answer details
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AnswerResponse {

        // Unique identifier of the answer
        private Long id;

        // Content of the answer
        private String content;

        // Total likes received by the answer
        private int likeCount;

        // Indicates whether the answer is approved
        private boolean approved;

        // ID of the associated question
        private Long questionId;

        // ID of the user who posted the answer
        private Long userId;

        // Username of the answer author
        private String username;

        // Timestamp when the answer was created
        private LocalDateTime createdAt;

        // Timestamp when the answer was last updated
        private LocalDateTime updatedAt;

        // List of comments associated with the answer
        private List<CommentDTO.CommentResponse> comments;
    }
}