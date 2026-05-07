package com.etharaAI.team_task_manager.dto;

import com.etharaAI.team_task_manager.entity.Project;
import com.etharaAI.team_task_manager.entity.Task;
import com.etharaAI.team_task_manager.enums.Role;
import lombok.Data;

import java.util.List;

@Data
public class UpdateRequestDTO {
    private String username;

    private String email;

    private Project project;

    private List<Task> tasks;
}
