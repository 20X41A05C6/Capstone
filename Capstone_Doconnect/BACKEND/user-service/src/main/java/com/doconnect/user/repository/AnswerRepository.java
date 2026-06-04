package com.doconnect.user.repository;

import com.doconnect.user.model.Answer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// Repository interface for performing Answer database operations
@Repository
public interface AnswerRepository extends JpaRepository<Answer, Long> {

    // Retrieves all approved answers for a specific question.
    // Returns answers that are approved by the admin.
    List<Answer> findByQuestionIdAndApprovedTrue(Long questionId);

    // Retrieves all answers posted by a specific user.
    // Returns the user's answer list.
    List<Answer> findByUserId(Long userId);

    // Retrieves all answers pending approval.
    // Returns answers that are not yet approved.
    List<Answer> findByApprovedFalse();

    // Retrieves all answers associated with a specific question.
    // Returns the complete answer list for that question.
    List<Answer> findByQuestionId(Long questionId);

    // Counts the total number of answers for a question.
    // Returns the answer count.
    long countByQuestionId(Long questionId);
}