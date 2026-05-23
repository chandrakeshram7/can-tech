package com.etharaAI.team_task_manager.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QueueSummaryResponse {

    private Long queueId;

    private String queueName;

    private int ticketCount;

    private int memberCount;
}