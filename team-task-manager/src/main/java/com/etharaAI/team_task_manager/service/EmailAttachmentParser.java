package com.etharaAI.team_task_manager.service;

import com.etharaAI.team_task_manager.entity.Ticket;
import com.etharaAI.team_task_manager.entity.TicketAttachment;
import com.etharaAI.team_task_manager.entity.TicketConversation;
import com.etharaAI.team_task_manager.repository.TicketAttachmentRepository; // Ensure this exists
import jakarta.mail.BodyPart;
import jakarta.mail.Message;
import jakarta.mail.Part;
import jakarta.mail.internet.MimeMultipart;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailAttachmentParser {

    private final TicketAttachmentRepository attachmentRepository; // ✅ Inject repository directly

    private static final String UPLOAD_DIR = System.getProperty("user.home") + "/team-task-attachments/";

    public void parseAndSaveAttachments(Message message, Ticket ticket, TicketConversation conversation) {
        try {
            log.info("Checking email for attachments... Content Type: {}", message.getContentType());

            if (message.isMimeType("multipart/*")) {
                MimeMultipart multipart = (MimeMultipart) message.getContent();
                extractMultipart(multipart, ticket, conversation);
            }
        } catch (Exception e) {
            log.error("CRITICAL EXCEPTION WHILE PARSING EMAIL ATTACHMENTS:", e);
        }
    }

    private void extractMultipart(MimeMultipart multipart, Ticket ticket, TicketConversation conversation) throws Exception {
        log.info("Multipart count found: {}", multipart.getCount());
        for (int i = 0; i < multipart.getCount(); i++) {
            BodyPart bodyPart = multipart.getBodyPart(i);
            String disposition = bodyPart.getDisposition();
            String fileName = bodyPart.getFileName();

            log.info("Part {}: Disposition: {}, FileName: {}, Mime: {}", i, disposition, fileName, bodyPart.getContentType());

            if (Part.ATTACHMENT.equalsIgnoreCase(disposition) || (fileName != null && !fileName.trim().isEmpty())) {
                saveFilePart(bodyPart, ticket, conversation);
            } else if (bodyPart.isMimeType("multipart/*")) {
                extractMultipart((MimeMultipart) bodyPart.getContent(), ticket, conversation);
            }
        }
    }

    private void saveFilePart(BodyPart part, Ticket ticket, TicketConversation conversation) throws Exception {
        String originalFileName = part.getFileName();
        String uniqueFileName = UUID.randomUUID().toString() + "_" + originalFileName;

        File directory = new File(UPLOAD_DIR);
        if (!directory.exists()) {
            boolean created = directory.mkdirs();
            log.info("Attachment directory created at user home: {}", created);
        }

        File targetFile = new File(UPLOAD_DIR + uniqueFileName);
        log.info("Writing file bytes to local disk storage path: {}", targetFile.getAbsolutePath());

        try (InputStream is = part.getInputStream(); FileOutputStream fos = new FileOutputStream(targetFile)) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }
        log.info("File written successfully to disk.");

        // Create attachment database record
        TicketAttachment attachment = new TicketAttachment();
        attachment.setFileName(originalFileName);
        attachment.setFileType(part.getContentType().split(";")[0]);
        attachment.setStoragePath(targetFile.getAbsolutePath());
        attachment.setCreatedAt(LocalDateTime.now());
        attachment.setTicket(ticket);
        attachment.setConversation(conversation);

        TicketAttachment savedRecord = attachmentRepository.save(attachment);
        log.info("Saved attachment metadata row to database with ID: {}", savedRecord.getId());
    }
}