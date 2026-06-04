package com.doconnect.user.repository;

import com.doconnect.user.model.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// Repository interface for performing Like database operations
@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {

    // Retrieves a like for a specific user and answer.
    // Returns the like if it exists.
    Optional<Like> findByUserIdAndAnswerId(Long userId, Long answerId);

    // Checks whether a user has already liked an answer.
    // Returns true if the like exists.
    boolean existsByUserIdAndAnswerId(Long userId, Long answerId);

    // Counts the total likes for a specific answer.
    // Returns the number of likes received.
    long countByAnswerId(Long answerId);
}