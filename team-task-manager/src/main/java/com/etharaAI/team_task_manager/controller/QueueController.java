package com.etharaAI.team_task_manager.controller;

import com.etharaAI.team_task_manager.dto.BulkQueueTicketRequest;
import com.etharaAI.team_task_manager.dto.CreateQueueRequest;
import com.etharaAI.team_task_manager.dto.QueueDashboardResponse;
import com.etharaAI.team_task_manager.dto.QueueSummaryResponse;
import com.etharaAI.team_task_manager.entity.SupportQueue;
import com.etharaAI.team_task_manager.service.QueueService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/queues")
@RequiredArgsConstructor
public class QueueController {

    private final QueueService queueService;

    // CREATE QUEUE
    @PostMapping
    public SupportQueue createQueue(@RequestBody CreateQueueRequest request) {
        return queueService.createQueue(request);
    }

    // GET ALL QUEUES
    @GetMapping
    public List<SupportQueue> getAllQueues() {
        return queueService.getAllQueues();
    }

    // GET QUEUE BY ID
    @GetMapping("/{id}")
    public SupportQueue getQueue(@PathVariable Long id) {
        return queueService.getQueue(id);
    }

    // ADD MEMBER TO QUEUE
    @PostMapping("/{queueId}/members/{userId}")
    public SupportQueue addMember(@PathVariable Long queueId,
                                  @PathVariable Long userId) {
        return queueService.addMember(queueId, userId);
    }

    @GetMapping("/{queueId}/dashboard")
    public QueueDashboardResponse getQueueDashboard(
            @PathVariable Long queueId
    ) {
        return queueService.getQueueDashboard(queueId);
    }

    @GetMapping("/summary")
    public List<QueueSummaryResponse> getQueueSummaries() {
        return queueService.getQueueSummaries();
    }

    @PostMapping("/{queueId}/tickets/add")
    public Map<String, String> addTicketsToQueue(
            @PathVariable Long queueId,
            @RequestBody BulkQueueTicketRequest request
    ) {

        queueService.addTicketsToQueue(
                queueId,
                request
        );

        return Map.of("ticket-addition","successful");
    }

}