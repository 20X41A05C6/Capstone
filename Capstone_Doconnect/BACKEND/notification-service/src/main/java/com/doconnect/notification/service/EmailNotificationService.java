package com.doconnect.notification.service;

import com.doconnect.notification.model.NotificationLog;
import com.doconnect.notification.repository.NotificationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationService {

    private final JavaMailSender mailSender;
    private final NotificationLogRepository logRepository;

    @Value("${admin.notification.email:admin@doconnect.com}")
    private String adminEmail;

    @Async
    public void notifyNewQuestion(Map<String, String> payload) {
        String subject = "DoConnect: New Question Posted";
        String body = String.format(
            "Hello Admin,\n\nA new question has been posted on DoConnect and requires your approval.\n\n" +
            "Question ID : %s\n" +
            "Title       : %s\n" +
            "Asked By    : %s\n\n" +
            "Please log in to the admin panel to review and approve or reject it.\n\n" +
            "-- DoConnect Team",
            payload.getOrDefault("questionId", "N/A"),
            payload.getOrDefault("title", "N/A"),
            payload.getOrDefault("askedBy", "N/A")
        );
        sendEmail(adminEmail, subject, body, "NEW_QUESTION", payload.toString());
    }

    @Async
    public void notifyNewAnswer(Map<String, String> payload) {
        String subject = "DoConnect: New Answer Posted";
        String body = String.format(
            "Hello Admin,\n\nA new answer has been posted on DoConnect and requires your approval.\n\n" +
            "Answer ID       : %s\n" +
            "Question Title  : %s\n" +
            "Answered By     : %s\n\n" +
            "Please log in to the admin panel to review and approve or reject it.\n\n" +
            "-- DoConnect Team",
            payload.getOrDefault("answerId", "N/A"),
            payload.getOrDefault("questionTitle", "N/A"),
            payload.getOrDefault("answeredBy", "N/A")
        );
        sendEmail(adminEmail, subject, body, "NEW_ANSWER", payload.toString());
    }

    private void sendEmail(String to, String subject, String body, String type, String payload) {
        NotificationLog logEntry = NotificationLog.builder()
            .type(type)
            .payload(payload)
            .sentTo(to)
            .build();
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            message.setFrom("noreply@doconnect.com");
            mailSender.send(message);
            logEntry.setSuccess(true);
            log.info("Notification email sent to {} for type {}", to, type);
        } catch (Exception e) {
            logEntry.setSuccess(false);
            logEntry.setErrorMessage(e.getMessage());
            log.warn("Failed to send email notification: {}", e.getMessage());
        } finally {
            logRepository.save(logEntry);
        }
    }

    public List<NotificationLog> getAllLogs() {
        return logRepository.findAllByOrderByCreatedAtDesc();
    }
}
