package com.doconnect.user.controller;

import com.doconnect.user.exception.ResourceNotFoundException;
import com.doconnect.user.model.Answer;
import com.doconnect.user.model.Question;
import com.doconnect.user.repository.AnswerRepository;
import com.doconnect.user.repository.QuestionRepository;
import com.doconnect.user.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// REST controller for admin operations on questions, answers, and users
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Actions (on User Service)")
public class AdminActionsController {

    // Repository for question database operations
    private final QuestionRepository questionRepository;

    // Repository for answer database operations
    private final AnswerRepository answerRepository;

    // Repository for user database operations
    private final UserRepository userRepository;

    // Deletes a question using its ID.
    // Removes the question from the database.
    @DeleteMapping("/questions/{id}")
    @Operation(summary = "Delete a question (admin)")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        Question q = questionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Question", id));
        questionRepository.delete(q);
        return ResponseEntity.noContent().build();
    }

    // Approves a pending question.
    // Updates the question status to APPROVED.
    @PatchMapping("/questions/{id}/approve")
    @Operation(summary = "Approve a question")
    public ResponseEntity<Void> approveQuestion(@PathVariable Long id) {
        Question q = questionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Question", id));
        q.setApproved(true);
        q.setStatus(Question.QuestionStatus.APPROVED);
        questionRepository.save(q);
        return ResponseEntity.ok().build();
    }

    // Closes a question and marks it as resolved.
    // Updates the question status to RESOLVED.
    @PatchMapping("/questions/{id}/close")
    @Operation(summary = "Close question (mark resolved)")
    public ResponseEntity<Void> closeQuestion(@PathVariable Long id) {
        Question q = questionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Question", id));
        q.setClosed(true);
        q.setStatus(Question.QuestionStatus.RESOLVED);
        questionRepository.save(q);
        return ResponseEntity.ok().build();
    }

    // Approves a pending answer.
    // Updates the answer approval status.
    @PatchMapping("/answers/{id}/approve")
    @Operation(summary = "Approve an answer")
    public ResponseEntity<Void> approveAnswer(@PathVariable Long id) {
        Answer a = answerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Answer", id));
        a.setApproved(true);
        answerRepository.save(a);
        return ResponseEntity.ok().build();
    }

    // Deletes an answer using its ID.
    // Removes the answer from the database.
    @DeleteMapping("/answers/{id}")
    @Operation(summary = "Delete an answer")
    public ResponseEntity<Void> deleteAnswer(@PathVariable Long id) {
        Answer a = answerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Answer", id));
        answerRepository.delete(a);
        return ResponseEntity.noContent().build();
    }

    // Retrieves all questions waiting for admin approval.
    // Returns a lightweight list of pending questions.
    @GetMapping("/questions/pending")
    @Operation(summary = "Get all pending questions (not yet approved)")
    public ResponseEntity<List<Map<String, Object>>> getPendingQuestions() {
        List<Map<String, Object>> result = questionRepository.findByApprovedFalse()
            .stream()
            .map(q -> {
                Map<String, Object> m = new HashMap<>();
                m.put("id", q.getId());
                m.put("title", q.getTitle());
                m.put("description", q.getDescription());
                m.put("tags", q.getTags());
                m.put("status", q.getStatus() != null ? q.getStatus().name() : "PENDING");
                m.put("approved", q.isApproved());
                m.put("closed", q.isClosed());
                m.put("username", q.getUser() != null ? q.getUser().getUsername() : "unknown");
                m.put("userId", q.getUser() != null ? q.getUser().getId() : null);
                m.put("answerCount", answerRepository.countByQuestionId(q.getId()));
                m.put("createdAt", q.getCreatedAt() != null ? q.getCreatedAt().toString() : null);
                return m;
            })
            .collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    // Retrieves all answers waiting for admin approval.
    // Returns a lightweight list of pending answers.
    @GetMapping("/answers/pending")
    @Operation(summary = "Get all pending answers (not yet approved)")
    public ResponseEntity<List<Map<String, Object>>> getPendingAnswers() {
        List<Map<String, Object>> result = answerRepository.findByApprovedFalse()
            .stream()
            .map(a -> {
                Map<String, Object> m = new HashMap<>();
                m.put("id", a.getId());
                m.put("content", a.getContent());
                m.put("approved", a.isApproved());
                m.put("likeCount", a.getLikeCount());
                m.put("username", a.getUser() != null ? a.getUser().getUsername() : "unknown");
                m.put("userId", a.getUser() != null ? a.getUser().getId() : null);
                m.put("questionId", a.getQuestion() != null ? a.getQuestion().getId() : null);
                m.put("createdAt", a.getCreatedAt() != null ? a.getCreatedAt().toString() : null);
                return m;
            })
            .collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    // Activates or deactivates a user account.
    // Toggles the user's current active status.
    @PatchMapping("/users/{id}/toggle-status")
    @Transactional
    @Operation(summary = "Toggle user active status")
    public ResponseEntity<Void> toggleUserStatus(@PathVariable Long id) {
        var user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User", id));

        user.setActive(!user.isActive());
        userRepository.save(user);

        return ResponseEntity.ok().build();
    }
}