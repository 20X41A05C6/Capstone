package com.doconnect.user.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

// Entity class representing a like given by a user to an answer
@Entity
@Table(name = "likes", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "answer_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Like {

    // Primary key of the like table
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // User who liked the answer
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Answer that received the like
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "answer_id", nullable = false)
    private Answer answer;

    // Stores the timestamp when the like was created
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}