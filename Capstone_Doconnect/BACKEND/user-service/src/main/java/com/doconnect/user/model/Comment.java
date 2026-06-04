package com.doconnect.user.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.time.LocalDateTime;

// Entity class representing a comment on an answer
@Entity
@Table(name = "comments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Comment {

    // Primary key of the comment table
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Content of the comment
    @NotBlank
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    // Answer associated with this comment
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "answer_id", nullable = false)
    private Answer answer;

    // User who posted the comment
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Stores the timestamp when the comment was created
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}