package com.doconnect.user.dto;

import com.doconnect.user.model.Question;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

// DTO class containing request and response models for question operations
public class QuestionDTO {

    // Request DTO for creating a new question
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRequest {

        // Title of the question
        @NotBlank(message = "Title is required")
        private String title;

        // Detailed description of the question
        @NotBlank(message = "Description is required")
        private String description;

        // Tags associated with the question
        private String tags;
    }

    // Request DTO for updating an existing question
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UpdateRequest {

        // Updated title of the question
        private String title;

        // Updated description of the question
        private String description;

        // Updated tags for the question
        private String tags;
    }

    // Response DTO containing question details
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class QuestionResponse {

        // Unique identifier of the question
        private Long id;

        // Title of the question
        private String title;

        // Description of the question
        private String description;

        // Tags associated with the question
        private String tags;

        // Current status of the question
        private Question.QuestionStatus status;

        // Indicates whether the question is approved
        private boolean approved;

        // Indicates whether the question is closed
        private boolean closed;

        // ID of the user who posted the question
        private Long userId;

        // Username of the question owner
        private String username;

        // Total number of answers for the question
        private int answerCount;

        // Timestamp when the question was created
        private LocalDateTime createdAt;

        // Timestamp when the question was last updated
        private LocalDateTime updatedAt;

        // List of answers associated with the question
        private List<AnswerDTO.AnswerResponse> answers;
    }
}