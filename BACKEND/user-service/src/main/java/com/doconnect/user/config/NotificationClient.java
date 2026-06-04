package com.doconnect.user.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.Map;

// Client class for communicating with the Notification Service
@Component
public class NotificationClient {

    // RestTemplate used to make HTTP requests to external services
    private final RestTemplate restTemplate;

    // URL of the Notification Service
    @Value("${notification-service.url:http://localhost:8083}")
    private String notificationServiceUrl;

    // Constructor-based dependency injection
    public NotificationClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // Sends notification when a new question is created.
    // Calls the notification service question endpoint.
    public void notifyNewQuestion(Map<String, String> payload) {
        String url = notificationServiceUrl + "/api/notifications/new-question";
        sendPost(url, payload);
    }

    // Sends notification when a new answer is submitted.
    // Calls the notification service answer endpoint.
    public void notifyNewAnswer(Map<String, String> payload) {
        String url = notificationServiceUrl + "/api/notifications/new-answer";
        sendPost(url, payload);
    }

    // Sends an HTTP POST request with JSON payload.
    // Used internally by notification methods.
    private void sendPost(String url, Map<String, String> payload) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> request =
                new HttpEntity<>(payload, headers);

        restTemplate.postForEntity(url, request, Void.class);
    }
}