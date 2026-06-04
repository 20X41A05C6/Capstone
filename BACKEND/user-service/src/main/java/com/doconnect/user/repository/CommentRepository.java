package com.doconnect.user.repository;

import com.doconnect.user.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// Repository interface for performing Comment database operations
@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    // Retrieves all comments associated with a specific answer.
    // Returns the list of comments for that answer.
    List<Comment> findByAnswerId(Long answerId);

    // Retrieves all comments posted by a specific user.
    // Returns the list of comments created by the user.
    List<Comment> findByUserId(Long userId);
}