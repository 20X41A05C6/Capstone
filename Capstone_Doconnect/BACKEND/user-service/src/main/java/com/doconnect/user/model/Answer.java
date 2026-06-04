package com.doconnect.user.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

// Entity class representing an answer posted for a question
@Entity
@Table(name = "answers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Answer {

    // Primary key of the answer table
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Content of the answer
    @NotBlank
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    // Total number of likes received by the answer
    @Column(name = "like_count")
    private int likeCount = 0;

    // Indicates whether the answer is approved by admin
    @Column(name = "is_approved")
    private boolean approved = false;

    // Question associated with this answer
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    // User who posted the answer
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // List of comments associated with this answer
    @JsonIgnore
    @OneToMany(mappedBy = "answer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Comment> comments;

    // Stores the answer creation timestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    // Stores the last update timestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Updates the modified timestamp before updating the answer
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}