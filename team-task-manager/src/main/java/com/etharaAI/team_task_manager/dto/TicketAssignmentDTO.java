package com.etharaAI.team_task_manager.dto;

import lombok.Data;

@Data
public class TicketAssignmentDTO {
    private String ticketNumber;
    private Long assignedMemberId;
    private Long projectId;
}
