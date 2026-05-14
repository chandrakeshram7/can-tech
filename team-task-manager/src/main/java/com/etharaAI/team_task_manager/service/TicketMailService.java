package com.etharaAI.team_task_manager.service;

import com.etharaAI.team_task_manager.entity.Ticket;
import com.etharaAI.team_task_manager.entity.TicketConversation;
import com.etharaAI.team_task_manager.repository.TicketConversationRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketMailService {

    private final JavaMailSender javaMailSender;
    private final TicketConversationRepository ticketConversationRepository;

    public void sendAcknowledgement(Ticket ticket, String originalMessageId) throws MessagingException {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setTo(ticket.getCustomerMail());
        helper.setSubject(
                "Re: ["+ ticket.getTicketNumber()+"]" + ticket.getSubject()
        );

        helper.setText(
                """
                Ticket Created Successfully
                
                Ticket Number: %s
                
                Status: OPEN
                
                """.formatted(ticket.getTicketNumber())
        );

        message.setHeader("In-Reply-To", originalMessageId);
        message.setHeader("References", originalMessageId);
        javaMailSender.send(message);
        log.info("ACK MAIL SENT");
    }


}
