package com.etharaAI.team_task_manager.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketQueueMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ALWAYS TRACE BACK TO TICKET
    private Long ticketId;

    private String ticketNumber;

    private Long fromQueueId;

    private Long toQueueId;

    private Long movedByUserId;

    private String comment;

    private LocalDateTime movedAt;
}