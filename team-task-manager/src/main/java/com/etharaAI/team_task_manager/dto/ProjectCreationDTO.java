package com.etharaAI.team_task_manager.dto;

import com.etharaAI.team_task_manager.entity.Users;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class ProjectCreationDTO {

    private Long id;

    private String projectName;

    private BigDecimal cost;

    private List<Long> memberIds;

    private String manager;

    private LocalDate startDate;

    private LocalDate endDate;

}
