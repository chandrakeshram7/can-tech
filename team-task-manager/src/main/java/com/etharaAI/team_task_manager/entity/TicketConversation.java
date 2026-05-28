package com.etharaAI.team_task_manager.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Data
public class TicketConversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ticketNumber;

    private String sender;

    @Column(columnDefinition = "TEXT")
    private String message;

    @OneToMany(mappedBy = "conversation", cascade = CascadeType.ALL, orphanRemoval = true)
    private java.util.List<TicketAttachment> attachments = new java.util.ArrayList<>();

    private String messageId;

    private String inReplyTo;

    private LocalDateTime createdAt;

    private String direction;

}