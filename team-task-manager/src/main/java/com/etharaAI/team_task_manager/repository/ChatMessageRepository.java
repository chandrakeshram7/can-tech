package com.etharaAI.team_task_manager.repository;

import com.etharaAI.team_task_manager.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // ✅ FIX: Explicit JPQL query with grouping parenthesis ensures both conversation perspectives are pulled using just two parameters
    @Query("SELECT m FROM ChatMessage m WHERE " +
            "(m.sender.id = :u1 AND m.receiver.id = :u2) OR " +
            "(m.sender.id = :u2 AND m.receiver.id = :u1) " +
            "ORDER BY m.createdAt ASC")
    List<ChatMessage> findConversationHistory(@Param("u1") Long user1Id, @Param("u2") Long user2Id);
}