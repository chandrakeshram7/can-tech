package com.etharaAI.team_task_manager.entity;

import com.etharaAI.team_task_manager.enums.MessageStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // ✅ Added Import
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_messages")
@Data
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
        SENDER
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id")
    // ✅ FIX: Block infinite serialization depth from spilling relationship proxies into JSON channel payload strings
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "tickets", "project", "queue"})
    private Users sender;

    /*
        RECEIVER
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id")
    // ✅ FIX: Block infinite serialization depth here as well
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "tickets", "project", "queue"})
    private Users receiver;

    /*
        MESSAGE CONTENT
     */
    @Column(columnDefinition = "TEXT")
    private String message;

    /*
        MESSAGE STATUS
     */
    @Enumerated(EnumType.STRING)
    private MessageStatus status;

    /*
        TIMESTAMP
     */
    private LocalDateTime createdAt;

    private String ticketNumber;
    private Long queueId;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (status == null) {
            status = MessageStatus.SENT;
        }
    }
}