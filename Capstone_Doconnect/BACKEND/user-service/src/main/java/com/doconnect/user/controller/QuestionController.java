package com.doconnect.user.controller;

import com.doconnect.user.dto.AnswerDTO;
import com.doconnect.user.dto.CommentDTO;
import com.doconnect.user.dto.QuestionDTO;
import com.doconnect.user.service.QuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// REST controller for managing questions, answers, comments, and likes
@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
@Tag(name = "Questions", description = "Question management endpoints")
public class QuestionController {

    // Service layer for question-related operations
    private final QuestionService questionService;

    // Creates a new question for the logged-in user.
    // Returns the created question details.
    @PostMapping
    @Operation(summary = "Ask a new question", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<QuestionDTO.QuestionResponse> createQuestion(
        @Valid @RequestBody QuestionDTO.CreateRequest request,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(questionService.createQuestion(request, userDetails.getUsername()));
    }

    // Retrieves all approved and open questions.
    // Returns the list of approved questions.
    @GetMapping("/approved")
    @Operation(summary = "Get all approved questions")
    public ResponseEntity<List<QuestionDTO.QuestionResponse>> getApprovedQuestions() {
        return ResponseEntity.ok(questionService.getApprovedQuestions());
    }

    // Retrieves question details using the question ID.
    // Returns question information along with answers.
    @GetMapping("/{id}")
    @Operation(summary = "Get question by ID with answers")
    public ResponseEntity<QuestionDTO.QuestionResponse> getQuestionById(@PathVariable Long id) {
        return ResponseEntity.ok(questionService.getQuestionById(id));
    }

    // Searches questions using the provided keyword.
    // Returns all matching questions.
    @GetMapping("/search")
    @Operation(summary = "Search questions by keyword")
    public ResponseEntity<List<QuestionDTO.QuestionResponse>> searchQuestions(@RequestParam String q) {
        return ResponseEntity.ok(questionService.searchQuestions(q));
    }

    // Retrieves all questions posted by the logged-in user.
    // Returns the user's question list.
    @GetMapping("/my")
    @Operation(summary = "Get current user's questions", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<QuestionDTO.QuestionResponse>> getMyQuestions(
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(questionService.getMyQuestions(userDetails.getUsername()));
    }

    // Updates an existing question owned by the user.
    // Returns the updated question details.
    @PutMapping("/{id}")
    @Operation(summary = "Update a question", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<QuestionDTO.QuestionResponse> updateQuestion(
        @PathVariable Long id,
        @Valid @RequestBody QuestionDTO.UpdateRequest request,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(questionService.updateQuestion(id, request, userDetails.getUsername()));
    }

    // Deletes a question owned by the user or admin.
    // Removes the question from the system.
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a question", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> deleteQuestion(
        @PathVariable Long id,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        questionService.deleteQuestion(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }

    // Adds a new answer to the specified question.
    // Returns the created answer details.
    @PostMapping("/{questionId}/answers")
    @Operation(summary = "Add an answer to a question", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<AnswerDTO.AnswerResponse> addAnswer(
        @PathVariable Long questionId,
        @Valid @RequestBody AnswerDTO.CreateRequest request,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(questionService.addAnswer(questionId, request, userDetails.getUsername()));
    }

    // Adds a comment to the specified answer.
    // Returns the created comment details.
    @PostMapping("/answers/{answerId}/comments")
    @Operation(summary = "Add a comment to an answer", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<CommentDTO.CommentResponse> addComment(
        @PathVariable Long answerId,
        @Valid @RequestBody CommentDTO.CreateRequest request,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(questionService.addComment(answerId, request, userDetails.getUsername()));
    }

    // Likes or unlikes the specified answer.
    // Returns the updated like status and count.
    @PostMapping("/answers/{answerId}/like")
    @Operation(summary = "Toggle like on an answer", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Map<String, Object>> toggleLike(
        @PathVariable Long answerId,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(questionService.toggleLike(answerId, userDetails.getUsername()));
    }
}