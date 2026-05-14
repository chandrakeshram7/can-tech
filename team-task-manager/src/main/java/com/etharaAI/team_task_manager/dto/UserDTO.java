package com.etharaAI.team_task_manager.dto;

import com.etharaAI.team_task_manager.entity.Project;
import com.etharaAI.team_task_manager.entity.Ticket;
import com.etharaAI.team_task_manager.enums.Role;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class UserDTO {
    private Long id;

    private String username;

    private String email;

    private Role role;

    private Project project;

    private List<Ticket> tickets;

    private LocalDateTime createdAt;
}

