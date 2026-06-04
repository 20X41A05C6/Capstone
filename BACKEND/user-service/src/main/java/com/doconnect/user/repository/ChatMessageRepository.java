package com.doconnect.user.repository;

import com.doconnect.user.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

// Repository interface for performing chat message database operations
@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // Retrieves all messages exchanged between two users.
    // Returns the conversation ordered by message timestamp.
    @Query("SELECT m FROM ChatMessage m WHERE " +
           "(m.sender.id = :userId1 AND m.receiver.id = :userId2) OR " +
           "(m.sender.id = :userId2 AND m.receiver.id = :userId1) " +
           "ORDER BY m.sentAt ASC")
    List<ChatMessage> findConversation(
            @Param("userId1") Long userId1,
            @Param("userId2") Long userId2);

    // Retrieves all unread messages for a specific user.
    // Returns messages where the read status is false.
    List<ChatMessage> findByReceiverIdAndReadFalse(Long receiverId);

    // Retrieves all users who have chatted with the specified user.
    // Returns a list of unique chat partner IDs.
    @Query("SELECT DISTINCT CASE WHEN m.sender.id = :userId THEN m.receiver.id ELSE m.sender.id END " +
           "FROM ChatMessage m WHERE m.sender.id = :userId OR m.receiver.id = :userId")
    List<Long> findChatPartners(@Param("userId") Long userId);
}