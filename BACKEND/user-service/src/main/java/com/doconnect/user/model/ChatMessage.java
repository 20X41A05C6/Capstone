package com.doconnect.user.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

// Entity class representing a chat message exchanged between users
@Entity
@Table(name = "chat_messages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessage {
	
    // Primary key of the chat message table
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Content of the chat message
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    // User who sent the message
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    // User who received the message
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    private User receiver;

    // Indicates whether the message has been read
    @Column(name = "is_read")
    private boolean read = false;

    // Stores the timestamp when the message was sent
    @Column(name = "sent_at")
    private LocalDateTime sentAt = LocalDateTime.now();
}