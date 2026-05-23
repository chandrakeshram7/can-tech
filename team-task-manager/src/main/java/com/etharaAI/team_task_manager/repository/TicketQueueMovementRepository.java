package com.etharaAI.team_task_manager.repository;

import com.etharaAI.team_task_manager.entity.TicketQueueMovement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketQueueMovementRepository
        extends JpaRepository<TicketQueueMovement, Long> {

    List<TicketQueueMovement>
    findByTicketNumberOrderByMovedAtDesc(
            String ticketNumber
    );
}