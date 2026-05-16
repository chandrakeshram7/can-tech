package com.etharaAI.team_task_manager.entity;

import com.etharaAI.team_task_manager.enums.TicketStatus;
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

    private String resolution;

    private LocalDateTime resolvedAt;

    private String resolvedBy;

}
