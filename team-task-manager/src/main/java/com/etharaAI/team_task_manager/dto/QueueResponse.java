package com.etharaAI.team_task_manager.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class QueueResponse {
    private Long id;
    private String name;
    private String description;
    private int memberCount;
    private int ticketCount;
}