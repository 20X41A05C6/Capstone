package com.doconnect.user.repository;

import com.doconnect.user.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

// Repository interface for performing Question database operations
@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    // Retrieves all approved and open questions
    List<Question> findByApprovedTrueAndClosedFalse();

    // Retrieves all questions posted by a specific user
    List<Question> findByUserId(Long userId);

    // Retrieves all questions that are pending approval
    List<Question> findByApprovedFalse();

    // Searches approved questions by title, description, or tags
    @Query("SELECT q FROM Question q WHERE q.approved = true AND q.closed = false AND " +
           "(LOWER(q.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(q.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(q.tags) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Question> searchQuestions(@Param("keyword") String keyword);

    // Retrieves approved questions matching the specified tag
    @Query("SELECT q FROM Question q WHERE q.approved = true AND q.closed = false AND " +
           "LOWER(q.tags) LIKE LOWER(CONCAT('%', :tag, '%'))")
    List<Question> findByTag(@Param("tag") String tag);
}