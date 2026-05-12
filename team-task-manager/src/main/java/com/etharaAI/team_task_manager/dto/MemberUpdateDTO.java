package com.etharaAI.team_task_manager.dto;

import lombok.Data;

import java.util.List;

@Data
public class MemberUpdateDTO {
    private List<Long> members;
}

