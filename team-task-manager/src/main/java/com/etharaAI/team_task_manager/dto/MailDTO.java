package com.etharaAI.team_task_manager.dto;

import lombok.Data;

@Data
public class MailDTO {
    private String to;
    private String subject;
    private String body;
}
