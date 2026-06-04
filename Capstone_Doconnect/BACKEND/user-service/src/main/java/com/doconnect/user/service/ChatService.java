package com.doconnect.user.service;

import com.doconnect.user.dto.ChatDTO;
import com.doconnect.user.exception.ResourceNotFoundException;
import com.doconnect.user.model.ChatMessage;
import com.doconnect.user.model.User;
import com.doconnect.user.repository.ChatMessageRepository;
import com.doconnect.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

// Service class for managing chat and messaging operations
@Service
@RequiredArgsConstructor
public class ChatService {

    // Repository for chat message database operations
    private final ChatMessageRepository chatMessageRepository;

    // Repository for user database operations
    private final UserRepository userRepository;

    // Sends a message from the logged-in user to another user.
    // Saves the message and returns the created message details.
    @Transactional
    public ChatDTO.MessageResponse sendMessage(
            ChatDTO.SendMessageRequest request,
            String senderUsername) {

        User sender = userRepository.findByUsername(senderUsername)
            .orElseThrow(() -> new ResourceNotFoundException("Sender not found"));

        User receiver = userRepository.findById(request.getReceiverId())
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Receiver", request.getReceiverId()));

        ChatMessage message = ChatMessage.builder()
            .content(request.getContent())
            .sender(sender)
            .receiver(receiver)
            .read(false)
            .build();

        return mapToResponse(chatMessageRepository.save(message));
    }

    // Retrieves all messages exchanged between two users.
    // Marks unread received messages as read.
    public List<ChatDTO.MessageResponse> getConversation(
            Long otherUserId,
            String username) {

        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<ChatMessage> messages =
            chatMessageRepository.findConversation(
                user.getId(),
                otherUserId);

        messages.stream()
            .filter(m -> m.getReceiver().getId().equals(user.getId())
                    && !m.isRead())
            .forEach(m -> {
                m.setRead(true);
                chatMessageRepository.save(m);
            });

        return messages.stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    // Retrieves all users who have chatted with the current user.
    // Returns a list of chat partner IDs.
    public List<Long> getChatPartners(String username) {

        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return chatMessageRepository.findChatPartners(user.getId());
    }

    // Converts a ChatMessage entity into a MessageResponse DTO.
    // Returns formatted message details for API responses.
    private ChatDTO.MessageResponse mapToResponse(ChatMessage msg) {

        return ChatDTO.MessageResponse.builder()
            .id(msg.getId())
            .content(msg.getContent())
            .senderId(msg.getSender().getId())
            .senderUsername(msg.getSender().getUsername())
            .receiverId(msg.getReceiver().getId())
            .receiverUsername(msg.getReceiver().getUsername())
            .read(msg.isRead())
            .sentAt(msg.getSentAt())
            .build();
    }
}