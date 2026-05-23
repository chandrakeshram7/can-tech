package com.etharaAI.team_task_manager.service;

import com.etharaAI.team_task_manager.dto.*;
import com.etharaAI.team_task_manager.entity.*;
import com.etharaAI.team_task_manager.exception.SupportQueueNotFound;
import com.etharaAI.team_task_manager.exception.TicketNotFoundException;
import com.etharaAI.team_task_manager.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QueueService {

    private final SupportQueueRepository queueRepository;
    private final TicketRepository ticketRepository;
    private final UsersRepository usersRepository;
    private final TicketQueueMovementRepository movementRepository;

    // CREATE QUEUE
    public SupportQueue createQueue(CreateQueueRequest request) {

        if (queueRepository.existsByQueueName(request.getName())) {
            throw new RuntimeException("Queue already exists");
        }

        SupportQueue queue = SupportQueue.builder()
                .queueName(request.getName())
                .description(request.getDescription())
                .createdAt(LocalDateTime.now())
                .build();

        return queueRepository.save(queue);
    }

    // GET ALL QUEUES
    public List<SupportQueue> getAllQueues() {
        return queueRepository.findAll();
    }

    // GET QUEUE
    public SupportQueue getQueue(Long id) {
        return queueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Queue not found"));
    }

    // ADD MEMBER
    public SupportQueue addMember(Long queueId, Long userId) {

        SupportQueue queue = getQueue(queueId);

        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!queue.getMembers().contains(user)) {
            queue.getMembers().add(user);
        }

        return queueRepository.save(queue);
    }

    // MOVE TICKET
    @Transactional
    public void moveTicket(
            Long ticketId,
            MoveTicketRequest request,
            Long movedByUserId
    ) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException("Ticket not found"));

        SupportQueue fromQueue = queueRepository
                .findById(request.getFromQueueId())
                .orElseThrow(() -> new SupportQueueNotFound("From Queue not found"));

        SupportQueue toQueue = queueRepository
                .findById(request.getToQueueId())
                .orElseThrow(() -> new SupportQueueNotFound("To Queue not found"));

        // SAME QUEUE VALIDATION
        if (fromQueue.getId().equals(toQueue.getId())) {
            throw new RuntimeException(
                    "Ticket is already in this queue"
            );
        }


        // UPDATE TICKET
        ticket.setQueue(toQueue);

        ticketRepository.save(ticket);

        // AUDIT LOG
        TicketQueueMovement movement = TicketQueueMovement.builder()
                .ticketId(ticketId)
                .ticketNumber(ticket.getTicketNumber())
                .fromQueueId(fromQueue.getId())
                .toQueueId(toQueue.getId())
                .movedByUserId(movedByUserId)
                .comment(request.getComment())
                .movedAt(LocalDateTime.now())
                .build();

        movementRepository.save(movement);
    }

    public QueueDashboardResponse getQueueDashboard(Long queueId) {

        SupportQueue queue = queueRepository.findById(queueId)
                .orElseThrow(() -> new RuntimeException("Queue not found"));

        // MEMBERS DTO
        List<QueueMemberResponse> members = queue.getMembers()
                .stream()
                .map(user -> QueueMemberResponse.builder()
                        .userId(user.getId())
                        .name(user.getUsername())
                        .email(user.getEmail())
                        .build())
                .toList();


        // TICKETS DTO
        List<QueueTicketResponse> tickets = queue.getTickets()
                .stream()
                .map(ticket -> QueueTicketResponse.builder()
                        .ticketId(ticket.getId())
                        .ticketTitle(ticket.getSubject())
                        .ticketStatus(ticket.getTicketStatus().name())
                        .priority("P1")
                        .assignedTo(
                                ticket.getAssignedMember() != null
                                        ? ticket.getAssignedMember().getUsername()
                                        : null
                        )
                        .createdBy(
                                ticket.getCustomerMail() != null
                                        ? ticket.getCustomerMail()
                                        : null
                        )
                        .build())
                .toList();

        return QueueDashboardResponse.builder()
                .queueId(queue.getId())
                .queueName(queue.getQueueName())
                .description(queue.getDescription())
                .memberCount(members.size())
                .ticketCount(tickets.size())
                .members(members)
                .tickets(tickets)
                .build();


    }

    public List<QueueSummaryResponse> getQueueSummaries() {

        return queueRepository.findAll()
                .stream()
                .map(queue -> QueueSummaryResponse.builder()
                        .queueId(queue.getId())
                        .queueName(queue.getQueueName())
                        .ticketCount(queue.getTickets().size())
                        .memberCount(queue.getMembers().size())
                        .build())
                .toList();
    }

    @Transactional
    public void addTicketsToQueue(
            Long queueId,
            BulkQueueTicketRequest request
    ) {

        SupportQueue queue = queueRepository
                .findById(queueId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Queue not found"
                        ));

        for (String ticketNumber :
                request.getTicketNumbers()) {

            Ticket ticket =
                    ticketRepository
                            .findByTicketNumber(
                                    ticketNumber
                            )
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "Ticket not found: "
                                                    + ticketNumber
                                    ));

            // OPTIONAL VALIDATIONS

            if (ticket.getQueue() != null) {

                throw new RuntimeException(
                        "Ticket already belongs to queue: "
                                + ticketNumber
                );
            }

            // ADD TO QUEUE
            ticket.setQueue(queue);

            ticketRepository.save(ticket);
        }
    }
}