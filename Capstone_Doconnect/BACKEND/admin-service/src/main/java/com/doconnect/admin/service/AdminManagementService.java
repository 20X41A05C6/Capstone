package com.doconnect.admin.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class AdminManagementService {

    // Injected RestTemplate bean
    private final RestTemplate restTemplate;

    @Value("${user-service.url:http://localhost:8081}")
    private String userServiceUrl;

    // Creates request headers with optional JWT token
    private HttpHeaders makeHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Adds authorization header if token is available
        if (token != null && !token.isBlank()) {
            headers.set("Authorization",
                token.startsWith("Bearer ") ? token : "Bearer " + token);
        }
        return headers;
    }

    // Executes GET request and returns response body
    private <T> T doGet(String path, String token,
                        ParameterizedTypeReference<T> responseType) {
        try {
            ResponseEntity<T> resp = restTemplate.exchange(
                userServiceUrl + path,
                HttpMethod.GET,
                new HttpEntity<>(makeHeaders(token)),
                responseType
            );
            return resp.getBody();

        // Handles client and server errors
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.error("GET {} returned {}: {}", path, e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("User-service error [" + e.getStatusCode() + "]: "
                + e.getResponseBodyAsString());

        // Handles service unavailability
        } catch (ResourceAccessException e) {
            log.error("GET {} - cannot reach user-service: {}", path, e.getMessage());
            throw new RuntimeException("Cannot reach user-service. Is it running on port 8081?");
        }
    }

    // Executes PATCH request
    private void doPatch(String path, String token) {
        try {

            HttpEntity<?> entity =
                    new HttpEntity<>(null, makeHeaders(token));

            ResponseEntity<String> response =
                    restTemplate.exchange(
                            userServiceUrl + path,
                            HttpMethod.PATCH,
                            entity,
                            String.class
                    );

            log.info("PATCH successful: {}", response.getStatusCode());

        } catch (HttpClientErrorException | HttpServerErrorException e) {

            log.error(
                    "PATCH {} returned {}: {}",
                    path,
                    e.getStatusCode(),
                    e.getResponseBodyAsString()
            );

            throw new RuntimeException(
                    "User-service error [" +
                            e.getStatusCode() +
                            "]: " +
                            e.getResponseBodyAsString()
            );

        } catch (ResourceAccessException e) {

            log.error("PATCH failed", e);

            throw new RuntimeException(
                    "PATCH Error: " + e.getMessage()
            );
        }
    }

    // Executes DELETE request
    private void doDelete(String path, String token) {
        try {
            restTemplate.exchange(
                userServiceUrl + path,
                HttpMethod.DELETE,
                new HttpEntity<>(makeHeaders(token)),
                Void.class
            );

        // Handles client and server errors
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.error("DELETE {} returned {}: {}", path, e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("User-service error [" + e.getStatusCode() + "]: "
                + e.getResponseBodyAsString());

        // Handles service unavailability
        } catch (ResourceAccessException e) {
            throw new RuntimeException("Cannot reach user-service. Is it running on port 8081?");
        }
    }

    // Retrieves all users from user-service
    public List<Map<String, Object>> getAllUsers(String token) {
        return doGet("/api/users", null,
            new ParameterizedTypeReference<List<Map<String, Object>>>() {});
    }

    // Retrieves a user by ID
    public Map<String, Object> getUserById(Long id, String token) {
        return doGet("/api/users/" + id, null,
            new ParameterizedTypeReference<Map<String, Object>>() {});
    }

    // Activates or deactivates a user account
    public void toggleUserStatus(Long id, String token) {
        doPatch("/api/admin/users/" + id + "/toggle-status", token);
    }

    // Retrieves all approved and pending questions
    public List<Map<String, Object>> getAllQuestions(String token) {
        List<Map<String, Object>> approved = new ArrayList<>();
        List<Map<String, Object>> pending = new ArrayList<>();

        // Fetches approved questions
        try {
            List<Map<String, Object>> a = doGet("/api/questions/approved", null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {});
            if (a != null) approved = a;
        } catch (Exception e) {
            log.warn("Could not fetch approved questions: {}", e.getMessage());
        }

        // Fetches pending questions
        try {
            List<Map<String, Object>> p = doGet("/api/admin/questions/pending", token,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {});
            if (p != null) pending = p;
        } catch (Exception e) {
            log.warn("Could not fetch pending questions: {}", e.getMessage());
        }

        // Combines approved and pending questions
        List<Map<String, Object>> all = new ArrayList<>(approved);
        all.addAll(pending);
        return all;
    }

    // Retrieves question details by ID
    public Map<String, Object> getQuestion(Long id) {
        return doGet("/api/questions/" + id, null,
            new ParameterizedTypeReference<Map<String, Object>>() {});
    }

    // Approves a question
    public void approveQuestion(Long id, String token) {
        doPatch("/api/admin/questions/" + id + "/approve", token);
    }

    // Closes a question
    public void closeQuestion(Long id, String token) {
        doPatch("/api/admin/questions/" + id + "/close", token);
    }

    // Deletes a question
    public void deleteQuestion(Long id, String token) {
        doDelete("/api/questions/" + id, token);
    }

    // Approves an answer
    public void approveAnswer(Long id, String token) {
        doPatch("/api/admin/answers/" + id + "/approve", token);
    }

    // Deletes an answer
    public void deleteAnswer(Long id, String token) {
        doDelete("/api/admin/answers/" + id, token);
    }

    // Retrieves all pending questions
    public List<Map<String, Object>> getPendingQuestions(String token) {
        return doGet("/api/admin/questions/pending", token,
            new ParameterizedTypeReference<List<Map<String, Object>>>() {});
    }

    // Retrieves all pending answers
    public List<Map<String, Object>> getPendingAnswers(String token) {
        return doGet("/api/admin/answers/pending", token,
            new ParameterizedTypeReference<List<Map<String, Object>>>() {});
    }
}