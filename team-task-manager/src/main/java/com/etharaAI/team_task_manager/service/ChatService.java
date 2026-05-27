package com.etharaAI.team_task_manager.service;

import com.etharaAI.team_task_manager.dto.ChatMessageDTO;
import com.etharaAI.team_task_manager.dto.ChatMessageResponseDTO;
import com.etharaAI.team_task_manager.entity.ChatMessage;
import com.etharaAI.team_task_manager.entity.Users;
import com.etharaAI.team_task_manager.enums.MessageStatus;
import com.etharaAI.team_task_manager.repository.ChatMessageRepository;
import com.etharaAI.team_task_manager.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final UsersRepository usersRepository;

    @Transactional
    public ChatMessageResponseDTO saveMessage(ChatMessageDTO dto){
        // ✅ OPTIMIZATION: getReferenceById creates high-speed proxies without hitting the DB, maximizing WebSocket performance
        Users sender = usersRepository.getReferenceById(dto.getSenderId());
        Users receiver = usersRepository.getReferenceById(dto.getReceiverId());

        ChatMessage message = new ChatMessage();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setMessage(dto.getMessage());
        message.setStatus(MessageStatus.SENT);

        ChatMessage saved = chatMessageRepository.save(message);

        return ChatMessageResponseDTO.builder()
                .id(saved.getId())
                .senderId(dto.getSenderId())
                .receiverId(dto.getReceiverId())
                .message(saved.getMessage())
                .status(saved.getStatus().name())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public List<ChatMessageResponseDTO> getConversation(Long senderId, Long receiverId){
        // ✅ FIX: Call the updated, cleanly grouped conversation query method
        List<ChatMessage> entities = chatMessageRepository.findConversationHistory(senderId, receiverId);

        return entities.stream().map(msg -> ChatMessageResponseDTO.builder()
                .id(msg.getId())
                .senderId(msg.getSender().getId())
                .receiverId(msg.getReceiver().getId())
                .message(msg.getMessage())
                .status(msg.getStatus().name())
                .createdAt(msg.getCreatedAt())
                .build()
        ).collect(Collectors.toList());
    }
}