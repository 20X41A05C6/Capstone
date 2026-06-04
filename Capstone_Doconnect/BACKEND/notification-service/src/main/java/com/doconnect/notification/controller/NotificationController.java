package com.doconnect.notification.controller;

import com.doconnect.notification.model.NotificationLog;
import com.doconnect.notification.service.EmailNotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {
    RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT,
    RequestMethod.PATCH, RequestMethod.DELETE, RequestMethod.OPTIONS
})
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Email notification service")
public class NotificationController {

    private final EmailNotificationService emailService;

    @PostMapping("/new-question")
    @Operation(summary = "Send notification for new question")
    public ResponseEntity<String> newQuestion(@RequestBody Map<String, String> payload) {
        emailService.notifyNewQuestion(payload);
        return ResponseEntity.ok("Notification queued");
    }

    @PostMapping("/new-answer")
    @Operation(summary = "Send notification for new answer")
    public ResponseEntity<String> newAnswer(@RequestBody Map<String, String> payload) {
        emailService.notifyNewAnswer(payload);
        return ResponseEntity.ok("Notification queued");
    }

    @GetMapping("/logs")
    @Operation(summary = "Get notification logs")
    public ResponseEntity<List<NotificationLog>> getLogs() {
        return ResponseEntity.ok(emailService.getAllLogs());
    }
}