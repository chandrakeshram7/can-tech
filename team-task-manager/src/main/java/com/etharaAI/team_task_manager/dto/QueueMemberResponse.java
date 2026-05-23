package com.etharaAI.team_task_manager.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QueueMemberResponse {

    private Long userId;

    private String name;

    private String email;
}