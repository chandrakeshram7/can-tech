package com.etharaAI.team_task_manager.dto;

import com.etharaAI.team_task_manager.entity.Project;
import com.etharaAI.team_task_manager.enums.Role;
import lombok.Data;

@Data
public class MemberDTO {

    private String username;

    private Role role;


}
