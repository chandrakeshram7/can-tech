package com.etharaAI.team_task_manager.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QueueTicketResponse {

    private Long ticketId;

    private String ticketTitle;

    private String ticketStatus;

    private String priority;

    private String assignedTo;

    private String createdBy;
}