package com.doconnect.user.controller;

import com.doconnect.user.dto.ChatDTO;
import com.doconnect.user.service.ChatService;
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

// REST controller for handling chat and messaging operations
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Tag(name = "Chat", description = "User chat functionality")
public class ChatController {

    // Service layer for chat-related operations
    private final ChatService chatService;

    // Sends a message to another user.
    // Returns the created message details.
    @PostMapping("/send")
    @Operation(summary = "Send a message", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ChatDTO.MessageResponse> sendMessage(
        @Valid @RequestBody ChatDTO.SendMessageRequest request,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(chatService.sendMessage(request, userDetails.getUsername()));
    }

    // Retrieves the conversation between the current user and another user.
    // Returns all exchanged messages in chronological order.
    @GetMapping("/conversation/{otherUserId}")
    @Operation(summary = "Get conversation with a user", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<ChatDTO.MessageResponse>> getConversation(
        @PathVariable Long otherUserId,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
            chatService.getConversation(
                otherUserId,
                userDetails.getUsername()
            )
        );
    }

    // Retrieves all users who have chatted with the current user.
    // Returns a list of chat partner IDs.
    @GetMapping("/partners")
    @Operation(summary = "Get list of chat partners", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<Long>> getChatPartners(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
            chatService.getChatPartners(userDetails.getUsername())
        );
    }
}