package com.etharaAI.team_task_manager.controller;

import com.etharaAI.team_task_manager.dto.MoveTicketRequest;
import com.etharaAI.team_task_manager.entity.Users;
import com.etharaAI.team_task_manager.repository.UsersRepository;
import com.etharaAI.team_task_manager.service.QueueService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/tickets")
@RequiredArgsConstructor
public class TicketMovementController {

    private final QueueService queueService;
    private final UsersRepository usersRepository;

    @PostMapping("/{ticketId}/move")
    public Map<String, String> moveTicket(
            @PathVariable Long ticketId,
            @RequestBody MoveTicketRequest request,
            Authentication authentication
    ) {

        Users user = (Users)authentication.getPrincipal();

        Users loggedUser = usersRepository.findByEmail(user.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        queueService.moveTicket(
                ticketId,
                request,
                loggedUser.getId()
        );

        return Map.of("ticket-movement","success");
    }
}