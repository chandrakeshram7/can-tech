package com.etharaAI.team_task_manager.service;

import com.etharaAI.team_task_manager.dto.TicketAssignmentDTO;
import com.etharaAI.team_task_manager.dto.TicketConversationDTO;
import com.etharaAI.team_task_manager.dto.TicketDTO;
import com.etharaAI.team_task_manager.dto.TicketResolutionDTO;
import com.etharaAI.team_task_manager.entity.Project;
import com.etharaAI.team_task_manager.entity.Ticket;
import com.etharaAI.team_task_manager.entity.TicketConversation;
import com.etharaAI.team_task_manager.entity.Users;
import com.etharaAI.team_task_manager.enums.TicketStatus;
import com.etharaAI.team_task_manager.exception.ProjectNotFoundException;
import com.etharaAI.team_task_manager.exception.TicketNotFoundException;
import com.etharaAI.team_task_manager.repository.ProjectRepository;
import com.etharaAI.team_task_manager.repository.TicketConversationRepository;
import com.etharaAI.team_task_manager.repository.TicketRepository;
import com.etharaAI.team_task_manager.repository.UsersRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketMailService {

    private final JavaMailSender javaMailSender;
    private final TicketConversationRepository ticketConversationRepository;
    private final TicketRepository ticketRepository;
    private final ModelMapper modelMapper;
    private final UsersRepository usersRepository;
    private final ProjectRepository projectRepository;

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

    public TicketDTO getTicketInfo(String ticketNumber){
        Ticket ticket = ticketRepository.findByTicketNumber(ticketNumber).orElseThrow(()-> new TicketNotFoundException("Ticket with ticket number "+ticketNumber +"not found"));
        TicketDTO ticketDTO = modelMapper.map(ticket, TicketDTO.class);
        List<TicketConversation> conversations = ticketConversationRepository.findByTicketNumber(ticketNumber);
        List<TicketConversationDTO> conversationDTOS = new ArrayList<>();
        for(TicketConversation conversation : conversations){
            TicketConversationDTO conversationDTO = new TicketConversationDTO();
            conversationDTO.setSender(conversation.getSender());
            conversationDTO.setMessage(conversation.getMessage());
            conversationDTO.setCreatedAt(conversation.getCreatedAt());
            conversationDTOS.add(conversationDTO);
        }
        ticketDTO.setConversations(conversationDTOS);
        return ticketDTO;
    }

    @Transactional
    public Map<String, String> assignTicket(TicketAssignmentDTO ticketAssignmentDTO) throws Exception{
        Users user  = usersRepository.findById(ticketAssignmentDTO.getAssignedMemberId()).orElseThrow(()-> new UsernameNotFoundException("User not found with id "+ ticketAssignmentDTO.getAssignedMemberId()));
        Project project = projectRepository.findById(ticketAssignmentDTO.getProjectId()).orElseThrow(()-> new ProjectNotFoundException("Project not found with id "+ ticketAssignmentDTO.getProjectId()));
        Ticket ticket = ticketRepository.findByTicketNumber(ticketAssignmentDTO.getTicketNumber()).orElseThrow(()-> new TicketNotFoundException("Ticket not found with ticket number "+ ticketAssignmentDTO.getTicketNumber()));

        ticket.setAssignedMember(user);
        ticket.setProject(project);
        ticket.setTicketStatus(TicketStatus.ASSIGNED);

        user.getTickets().add(ticket);
        project.getTickets().add(ticket);

        ticketRepository.save(ticket);
        usersRepository.save(user);
        projectRepository.save(project);

        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setTo(ticket.getCustomerMail());
        helper.setSubject(
                "Re: ["+ ticket.getTicketNumber()+"]" + ticket.getSubject()
        );

        String html = """
        <h3>Ticket Assigned Successfully</h3>

        <p>
        <b>Ticket Number:</b> %s
        </p>

        <p>
        <b>Status:</b> ASSIGNED
        </p>

        <p>
        <b>Assigned Member:</b> %s
        </p>
        """
                .formatted(
                        ticket.getTicketNumber(),
                        user.getUsername()
                );

        helper.setText(html, true);

        message.setHeader("In-Reply-To", ticket.getOriginalMessageId());
        message.setHeader("References", ticket.getOriginalMessageId());
        javaMailSender.send(message);
        log.info("TICKET ASSIGNED SUCCESSFULLY");

        return Map.of("ticket-assignment", "successful");
    }


    @Transactional
    public Map<String, String> resolveTicket(TicketResolutionDTO ticketResolutionDTO) throws MessagingException {
        Ticket ticket = ticketRepository.findByTicketNumber(ticketResolutionDTO.getTicketNumber()).orElseThrow(()-> new TicketNotFoundException("Ticket not found with number "+ ticketResolutionDTO.getTicketNumber()));

        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setTo(ticket.getCustomerMail());
        helper.setSubject(
                "Re: ["+ ticket.getTicketNumber()+"]" + ticket.getSubject()
        );

        Users user = (Users)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String username = user.getUsername();

        String html = """
        <h3>Ticket Resolved successfully</h3>

        <p>
        <b>Ticket Number:</b> %s
        </p>

        <p>
        <b>Status:</b> RESOLVED
        </p>

        <p>
        <b>Assigned Member:</b> %s
        </p>
        
        <p>
        <b>Resolved By:</b> %s
        </p>
        
        <p>
        <b>Resolution : </b> %s
        </p>
        
        
        """
                .formatted(
                        ticket.getTicketNumber(),
                        ticket.getAssignedMember().getUsername(),
                        username,
                        ticketResolutionDTO.getResolution()
                );

        helper.setText(html, true);

        ticket.setTicketStatus(TicketStatus.RESOLVED);
        ticket.setResolvedAt(LocalDateTime.now());
        ticket.setResolvedBy(username);
        ticket.setResolution(ticketResolutionDTO.getResolution());
        ticketRepository.save(ticket);
        message.setHeader("In-Reply-To", ticket.getOriginalMessageId());
        message.setHeader("References", ticket.getOriginalMessageId());
        javaMailSender.send(message);
        log.info("TICKET RESOLVED SUCCESSFULLY");

        return Map.of("ticket-resolution", "successful");
    }



    public List<TicketDTO> getTicketWithStatus(TicketStatus ticketStatus){
        List<Ticket> tickets = ticketRepository.findByTicketStatus(ticketStatus);
        return tickets.stream()
                .map(ticket ->  modelMapper.map(ticket, TicketDTO.class))
                .toList();
    }

    public List<TicketDTO> getTicketWithProject(Long id){
        Project project = projectRepository.findById(id).orElseThrow(()-> new ProjectNotFoundException("Project not found with id " + id));
        List<Ticket> tickets = ticketRepository.findByProject(project);
        return tickets.stream()
                .map(ticket -> modelMapper.map(ticket, TicketDTO.class))
                .toList();
    }

    public List<TicketDTO> getTicketByAssignedMember(String email){
        Users user = usersRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found with email "+ email));
        List<Ticket> tickets = user.getTickets();
        return tickets.stream()
                .map(ticket -> modelMapper.map(ticket, TicketDTO.class))
                .toList();

    }












}
