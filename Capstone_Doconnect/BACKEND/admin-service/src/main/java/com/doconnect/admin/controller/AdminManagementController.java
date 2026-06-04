package com.doconnect.admin.controller;

import com.doconnect.admin.service.AdminManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// REST controller for admin management operations
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Management")
public class AdminManagementController {

    // Service for managing users, questions, and answers
    private final AdminManagementService managementService;

    // Extracts JWT token from request header
    private String token(HttpServletRequest req) {
        return req.getHeader("Authorization");
    }

    // Retrieves all users
    @GetMapping("/users")
    @Operation(summary = "Get all users", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<Map<String, Object>>> getAllUsers(HttpServletRequest req) {
        return ResponseEntity.ok(managementService.getAllUsers(token(req)));
    }

    // Retrieves a user by ID
    @GetMapping("/users/{id}")
    @Operation(summary = "Get user by ID", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id, HttpServletRequest req) {
        return ResponseEntity.ok(managementService.getUserById(id, token(req)));
    }

    // Activates or deactivates a user account
    @PatchMapping("/users/{id}/toggle-status")
    @Operation(summary = "Activate or deactivate user", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<String> toggleUserStatus(@PathVariable Long id, HttpServletRequest req) {
        managementService.toggleUserStatus(id, token(req));
        return ResponseEntity.ok("User status toggled");
    }

    // Retrieves all questions
    @GetMapping("/questions")
    @Operation(summary = "Get all questions", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<Map<String, Object>>> getAllQuestions(HttpServletRequest req) {
        return ResponseEntity.ok(managementService.getAllQuestions(token(req)));
    }

    // Retrieves question details by ID
    @GetMapping("/questions/{id}")
    @Operation(summary = "Get question by ID", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Map<String, Object>> getQuestion(@PathVariable Long id, HttpServletRequest req) {
        return ResponseEntity.ok(managementService.getQuestion(id));
    }

    // Approves a question
    @PatchMapping("/questions/{id}/approve")
    @Operation(summary = "Approve a question", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<String> approveQuestion(@PathVariable Long id, HttpServletRequest req) {
        managementService.approveQuestion(id, token(req));
        return ResponseEntity.ok("Question approved");
    }

    // Closes a question as resolved
    @PatchMapping("/questions/{id}/close")
    @Operation(summary = "Close a question (mark as resolved)", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<String> closeQuestion(@PathVariable Long id, HttpServletRequest req) {
        managementService.closeQuestion(id, token(req));
        return ResponseEntity.ok("Question closed");
    }

    // Deletes a question
    @DeleteMapping("/questions/{id}")
    @Operation(summary = "Delete a question", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<String> deleteQuestion(@PathVariable Long id, HttpServletRequest req) {
        managementService.deleteQuestion(id, token(req));
        return ResponseEntity.ok("Question deleted");
    }

    // Approves an answer
    @PatchMapping("/answers/{id}/approve")
    @Operation(summary = "Approve an answer", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<String> approveAnswer(@PathVariable Long id, HttpServletRequest req) {
        managementService.approveAnswer(id, token(req));
        return ResponseEntity.ok("Answer approved");
    }

    // Deletes an answer
    @DeleteMapping("/answers/{id}")
    @Operation(summary = "Delete an answer", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<String> deleteAnswer(@PathVariable Long id, HttpServletRequest req) {
        managementService.deleteAnswer(id, token(req));
        return ResponseEntity.ok("Answer deleted");
    }

    // Retrieves all pending questions
    @GetMapping("/questions/pending")
    @Operation(summary = "Get pending questions")
    public ResponseEntity<List<Map<String, Object>>> getPendingQuestions(HttpServletRequest req) {
        return ResponseEntity.ok(managementService.getPendingQuestions(token(req)));
    }

    // Retrieves all pending answers
    @GetMapping("/answers/pending")
    @Operation(summary = "Get pending answers")
    public ResponseEntity<List<Map<String, Object>>> getPendingAnswers(HttpServletRequest req) {
        return ResponseEntity.ok(managementService.getPendingAnswers(token(req)));
    }
}