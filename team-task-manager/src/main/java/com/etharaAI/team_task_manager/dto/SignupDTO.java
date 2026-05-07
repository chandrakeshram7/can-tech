package com.etharaAI.team_task_manager.dto;

import com.etharaAI.team_task_manager.entity.Project;
import com.etharaAI.team_task_manager.entity.Task;
import com.etharaAI.team_task_manager.enums.Role;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SignupDTO {

    private Long id;

    private String username;

    private String email;

    private String password;

    private Project project;

    private List<Task> tasks;

    private LocalDateTime createdAt;
}
