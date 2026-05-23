package com.etharaAI.team_task_manager.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QueueDashboardResponse {

    private Long queueId;

    private String queueName;

    private String description;

    private int ticketCount;

    private int memberCount;

    private List<QueueTicketResponse> tickets;

    private List<QueueMemberResponse> members;
}