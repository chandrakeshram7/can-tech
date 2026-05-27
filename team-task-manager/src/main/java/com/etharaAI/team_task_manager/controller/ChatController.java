package com.etharaAI.team_task_manager.controller;

import com.etharaAI.team_task_manager.advices.APIResponse;
import com.etharaAI.team_task_manager.dto.ChatMessageResponseDTO;
import com.etharaAI.team_task_manager.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;

    // ✅ FIX: Standardized return type directly maps our clean List DTO structure downstream
    @GetMapping("/conversation")
    public ResponseEntity<APIResponse<List<ChatMessageResponseDTO>>> getConversation(
            @RequestParam Long senderId,
            @RequestParam Long receiverId
    ) {
        return new ResponseEntity<>(new APIResponse<>(chatService.getConversation(senderId, receiverId)), HttpStatus.OK);
    }
}