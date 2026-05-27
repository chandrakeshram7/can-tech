package com.etharaAI.team_task_manager.controller;

import com.etharaAI.team_task_manager.dto.ChatMessageDTO;
import com.etharaAI.team_task_manager.dto.ChatMessageResponseDTO;
import com.etharaAI.team_task_manager.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final ChatService chatService;
    private final SimpMessagingTemplate simpMessagingTemplate;

    @MessageMapping("/chat.send")
    public void sendMessage(ChatMessageDTO dto){
        ChatMessageResponseDTO response = chatService.saveMessage(dto);

        // ✅ FIX: Clean slash separation prevents object concatenation string errors on subscriber paths
        simpMessagingTemplate.convertAndSend("/topic/messages/" + dto.getReceiverId(), response);
        simpMessagingTemplate.convertAndSend("/topic/messages/" + dto.getSenderId(), response);
    }
}