package com.etharaAI.team_task_manager.dto;

import lombok.Data;

@Data
public class MoveTicketRequest {
    private Long fromQueueId;
    private Long toQueueId;
    private String comment;
}