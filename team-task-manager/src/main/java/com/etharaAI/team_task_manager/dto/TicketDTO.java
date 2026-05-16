package com.etharaAI.team_task_manager.dto;

import com.etharaAI.team_task_manager.enums.TicketStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TicketDTO {

    private Long id;

    private String subject;

    private String ticketNumber;

    private ProjectDispDTO project;

    private String customerMail;

    private TicketStatus ticketStatus;

    private MemberDTO assignedMember;

    private LocalDateTime createdAt;

    private LocalDate deadline;

    private String originalMessageId;

    private String lastMessageId;

    private List<TicketConversationDTO> conversations;

}
