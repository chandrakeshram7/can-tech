package com.etharaAI.team_task_manager.dto;

import lombok.Data;

@Data
public class ChatMessageDTO {

    private Long senderId;

    private Long receiverId;

    private String message;
}