package com.etharaAI.team_task_manager.dto;

import com.etharaAI.team_task_manager.enums.TicketStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TicketCreationDTO {

    private String subject;

    private String ticketNumber;

    private String customerMail;

    private TicketStatus ticketStatus;

    private LocalDate deadline;

    private String originalMessageId;

    private String lastMessageId;
}
