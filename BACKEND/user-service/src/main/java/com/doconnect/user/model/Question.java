package com.doconnect.user.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

// Entity class representing a question posted by a user
@Entity // Maps this class to a database table
@Table(name = "questions") // Specifies the table name as 'questions'
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Question {

    // Primary key of the question table
    @Id // Marks this field as the primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-generates ID values
    private Long id;

    // Title of the question
    @NotBlank
    @Column(nullable = false)
    private String title;

    // Detailed description of the question
    @NotBlank
    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    // Tags associated with the question
    private String tags;

    // Current status of the question
    @Enumerated(EnumType.STRING)
    private QuestionStatus status = QuestionStatus.PENDING;

    // Indicates whether the question is approved by admin
    @Column(name = "is_approved")
    private boolean approved = false;

    // Indicates whether the question is closed
    @Column(name = "is_closed")
    private boolean closed = false;

    // User who posted the question
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // List of answers associated with this question
    @JsonIgnore
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Answer> answers;

    // Stores the question creation timestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    // Stores the last update timestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Updates the modified timestamp before updating the question
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Defines available statuses for a question
    public enum QuestionStatus {
        PENDING, APPROVED, REJECTED, RESOLVED, CLOSED
    }
}