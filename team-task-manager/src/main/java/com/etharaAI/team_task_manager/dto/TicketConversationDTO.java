package com.etharaAI.team_task_manager.dto;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TicketConversationDTO {

    private String sender;

    private String message;

    private LocalDateTime createdAt;

}
