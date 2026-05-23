package com.etharaAI.team_task_manager.dto;

import lombok.Data;

@Data
public class CreateQueueRequest {
    private String name;
    private String description;
}