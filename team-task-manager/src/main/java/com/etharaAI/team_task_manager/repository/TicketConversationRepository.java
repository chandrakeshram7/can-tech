package com.etharaAI.team_task_manager.repository;

import com.etharaAI.team_task_manager.entity.TicketConversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketConversationRepository extends JpaRepository<TicketConversation, Long> {
    boolean existsByMessageId(
            String messageId
    );

    List<TicketConversation> findByTicketNumber(String ticketNumber);
}
