package com.etharaAI.team_task_manager.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TicketConversationDTO {

    // ✅ Added tracking identifier property to safely generate unique index keys in your React DOM list maps
    private Long id;

    private String ticketNumber;

    private String sender;

    private String message;

    private String direction; // e.g., "INBOUND" or "OUTBOUND"

    private LocalDateTime createdAt;

    // ✅ FIX: Added the nested attachments array transfer metadata layer
    private List<AttachmentDTO> attachments;
}