package com.etharaAI.team_task_manager.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class TicketConversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ticketNumber;

    private String sender;

    @Column(columnDefinition = "TEXT")
    private String message;

    private String messageId;

    private String inReplyTo;

    private LocalDateTime createdAt;

    private String direction;

}