package com.etharaAI.team_task_manager.repository;

import com.etharaAI.team_task_manager.entity.TicketAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketAttachmentRepository extends JpaRepository<TicketAttachment, Long> {
    List<TicketAttachment> findByTicketId(Long ticketId);
    List<TicketAttachment> findByConversationId(Long conversationId);
}
