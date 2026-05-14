package com.etharaAI.team_task_manager.dto;

import com.etharaAI.team_task_manager.entity.Ticket;
import com.etharaAI.team_task_manager.entity.Users;
import com.etharaAI.team_task_manager.enums.ProjectStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProjectDTO {

    private Long id;

    private String projectName;

    private BigDecimal cost;

    private List<Ticket> tickets;

    private List<MemberDTO> members;

    private String manager;

    private LocalDate startDate;

    private LocalDate endDate;

    private ProjectStatus projectStatus;


    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
