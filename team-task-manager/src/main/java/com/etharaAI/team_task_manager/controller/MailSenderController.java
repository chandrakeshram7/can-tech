package com.etharaAI.team_task_manager.controller;

import com.etharaAI.team_task_manager.advices.APIResponse;
import com.etharaAI.team_task_manager.dto.MailDTO;
import com.etharaAI.team_task_manager.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/mail")
public class MailSenderController {

    private final EmailService emailService;

    @PostMapping("/send")
    public ResponseEntity<APIResponse<Map<String, String>>> sendMail(@RequestBody  MailDTO mailDTO){
        emailService.sendMail(mailDTO.getTo(), mailDTO.getSubject(), mailDTO.getBody());
        return ResponseEntity.ok(new APIResponse<>(Map.of("mail-sent", "successful"))) ;
    }
}
