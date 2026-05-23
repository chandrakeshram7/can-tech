package com.etharaAI.team_task_manager.repository;

import com.etharaAI.team_task_manager.entity.Project;
import com.etharaAI.team_task_manager.entity.Ticket;
import com.etharaAI.team_task_manager.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    Optional<Ticket> findByTicketNumber(String ticketNumber);

    Optional<Ticket> findByOriginalMessageId(String messageId);

    Optional<Ticket> findByLastMessageId(String messageId);

    List<Ticket> findByProject(Project project);

    List<Ticket> findByTicketStatus(TicketStatus ticketStatus);


    List<Ticket> findAllByOrderByCreatedAtDesc();
}
