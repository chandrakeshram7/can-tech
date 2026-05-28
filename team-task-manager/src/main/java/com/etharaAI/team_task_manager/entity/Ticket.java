package com.etharaAI.team_task_manager.entity;

import com.etharaAI.team_task_manager.enums.TicketStatus;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ticketNumber;

    private String subject;

    private String customerMail;

    @Enumerated(EnumType.STRING)
    private TicketStatus ticketStatus;

    private String originalMessageId;

    private String lastMessageId;

    private LocalDate deadline;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;

    @ManyToOne()
    @JoinColumn(name = "users_id")
    private Users assignedMember;

    @ManyToOne
    @JoinColumn(name = "queue_id")
    @JsonBackReference
    private SupportQueue queue;

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    private java.util.List<TicketAttachment> attachments = new java.util.ArrayList<>();

    private String resolution;

    private LocalDateTime resolvedAt;

    private String resolvedBy;

}
