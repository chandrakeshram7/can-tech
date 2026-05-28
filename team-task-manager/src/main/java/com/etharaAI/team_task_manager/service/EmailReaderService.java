package com.etharaAI.team_task_manager.service;

import com.etharaAI.team_task_manager.entity.Ticket;
import com.etharaAI.team_task_manager.entity.TicketConversation;
import com.etharaAI.team_task_manager.enums.TicketStatus;
import com.etharaAI.team_task_manager.repository.TicketConversationRepository;
import com.etharaAI.team_task_manager.repository.TicketRepository;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailReaderService {

    private final TicketMailService ticketMailService;
    private final TicketRepository ticketRepository;
    private final TicketConversationRepository ticketConversationRepository;
    private final EmailAttachmentParser emailAttachmentParser; // ✅ FIXED: Inject your attachment parser instance

    @Value("${spring.mail.username}")
    private String username;

    @Value("${spring.mail.password}")
    private String password;

    private Properties getImapProperties() {
        Properties properties = new Properties();
        properties.put("mail.store.protocol", "imaps");
        properties.put("mail.imap.host", "imap.gmail.com");
        properties.put("mail.imap.port", "993");
        properties.put("mail.imap.connectiontimeout", "5000");
        properties.put("mail.imap.timeout", "5000");
        return properties;
    }

    @Scheduled(fixedDelay = 30000)
    @Transactional
    public void readEmails() {
        try {
            Session session = Session.getInstance(getImapProperties());
            Store store = session.getStore("imaps");
            store.connect("imap.gmail.com", username, password);

            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_WRITE);

            int totalMessagesCount = inbox.getMessageCount();
            log.info("TOTAL MAIL COUNT IN INBOX: {}", totalMessagesCount);

            if (totalMessagesCount > 0) {
                int start = Math.max(1, totalMessagesCount - 99);
                Message[] messages = inbox.getMessages(start, totalMessagesCount);

                FetchProfile fp = new FetchProfile();
                fp.add(FetchProfile.Item.ENVELOPE);
                fp.add(FetchProfile.Item.FLAGS);
                fp.add(UIDFolder.FetchProfileItem.CONTENT_INFO);
                inbox.fetch(messages, fp);

                for (Message msg : messages) {
                    MimeMessage mimeMessage = (MimeMessage) msg;
                    processMessage(mimeMessage);
                    mimeMessage.setFlag(Flags.Flag.SEEN, true);
                }
            }
            inbox.close(false);

            readSentEmails(store);
            store.close();
        } catch (Exception e) {
            log.error("Error during email polling execution", e);
        }
    }

    private void processMessage(MimeMessage mimeMessage) {
        try {
            String messageId = mimeMessage.getMessageID();

            if (ticketConversationRepository.existsByMessageId(messageId)) {
                return;
            }

            String subject = mimeMessage.getSubject();
            String sender = ((InternetAddress) mimeMessage.getFrom()[0]).getAddress();
            String body = extractText(mimeMessage);
            String inReplyTo = mimeMessage.getHeader("In-Reply-To", null);

            Optional<Ticket> existingTicket = findExistingTicket(subject, inReplyTo);

            if (existingTicket.isPresent()) {
                // ✅ FIXED: Pass mimeMessage down so attachments can be pulled out on replies
                appendConversation(existingTicket.get(), sender, body, messageId, inReplyTo, mimeMessage);
                log.info("EXISTING TICKET UPDATED FOR MSG ID: {}", messageId);
            } else {
                // ✅ FIXED: Pass mimeMessage down so attachments can be pulled out on creation
                createNewTicket(subject, sender, body, messageId, mimeMessage);
                log.info("NEW TICKET CREATED FOR MSG ID: {}", messageId);
            }
        } catch (Exception ex) {
            log.error("Error processing incoming message", ex);
        }
    }

    // ✅ FIXED: Method now intercepts and handles the multi-part attachments for new tickets
    protected void createNewTicket(String subject, String sender, String body, String messageId, MimeMessage rawMail) throws Exception {
        Ticket ticket = new Ticket();
        String ticketNumber = "TKT-" + System.currentTimeMillis();

        ticket.setTicketNumber(ticketNumber);
        ticket.setSubject(subject);
        ticket.setCustomerMail(sender);
        ticket.setTicketStatus(TicketStatus.OPEN);
        ticket.setOriginalMessageId(messageId);
        ticket.setLastMessageId(messageId);
        ticket.setCreatedAt(LocalDateTime.now());

        Ticket savedTicket = ticketRepository.save(ticket);
        TicketConversation conversation = saveConversation(savedTicket, sender, body, messageId, null, "INBOUND");

        // ✅ AUTOMATICALLY PERSIST ATTACHMENTS FOR NEW INCOMING TICKETS
        emailAttachmentParser.parseAndSaveAttachments(rawMail, savedTicket, conversation);

        sendAsyncAcknowledgement(savedTicket, messageId);
    }

    @Async
    protected void sendAsyncAcknowledgement(Ticket ticket, String messageId) {
        try {
            ticketMailService.sendAcknowledgement(ticket, messageId);
        } catch (Exception e) {
            log.error("Failed to send async acknowledgment for ticket: {}", ticket.getTicketNumber(), e);
        }
    }

    // ✅ FIXED: Method now captures multi-part data maps for email replies threads
    protected void appendConversation(Ticket ticket, String sender, String body, String messageId, String inReplyTo, MimeMessage rawMail) throws Exception {
        TicketConversation conversation = saveConversation(ticket, sender, body, messageId, inReplyTo, "INBOUND");

        // ✅ AUTOMATICALLY PERSIST ATTACHMENTS FOR CONVERSATION TIMELINE REPLIES
        emailAttachmentParser.parseAndSaveAttachments(rawMail, ticket, conversation);

        ticket.setLastMessageId(messageId);
        ticket.setTicketStatus(TicketStatus.RE_OPENED);
        ticketRepository.save(ticket);
    }

    // ✅ FIXED: Uncommented and activated direction parsing to fix layout orientation on your UI history table
    private TicketConversation saveConversation(Ticket ticket, String sender, String body, String messageId, String inReplyTo, String direction) {
        TicketConversation conversation = new TicketConversation();
        conversation.setTicketNumber(ticket.getTicketNumber());
        conversation.setSender(sender);
        conversation.setMessage(body);
        conversation.setMessageId(messageId);
        conversation.setInReplyTo(inReplyTo);
        conversation.setCreatedAt(LocalDateTime.now());
        conversation.setDirection(direction); // ✅ Active and working now

        return ticketConversationRepository.save(conversation);
    }

    private void readSentEmails(Store store) {
        try {
            Folder sentFolder = store.getFolder("[Gmail]/Sent Mail");
            sentFolder.open(Folder.READ_ONLY);

            Message[] messages = sentFolder.getMessages();
            int totalMessages = messages.length;

            int start = Math.max(0, totalMessages - 30);
            int count = totalMessages - start;

            if (count > 0) {
                Message[] recentSent = new Message[count];
                System.arraycopy(messages, start, recentSent, 0, count);

                FetchProfile fp = new FetchProfile();
                fp.add(FetchProfile.Item.ENVELOPE);
                sentFolder.fetch(recentSent, fp);

                for (Message msg : recentSent) {
                    processSentMessage((MimeMessage) msg);
                }
            }
            sentFolder.close(false);
        } catch (Exception e) {
            log.error("Error reading sent folder", e);
        }
    }

    private void processSentMessage(MimeMessage mimeMessage) {
        try {
            String messageId = mimeMessage.getSubject() != null ? mimeMessage.getMessageID() : null;
            if (messageId == null || ticketConversationRepository.existsByMessageId(messageId)) {
                return;
            }

            String subject = mimeMessage.getSubject();
            String inReplyTo = mimeMessage.getHeader("In-Reply-To", null);

            Optional<Ticket> existingTicket = findExistingTicket(subject, inReplyTo);
            if (existingTicket.isPresent()) {
                String body = extractText(mimeMessage);
                Ticket ticket = existingTicket.get();

                // ✅ FIXED: Pass OUTGOING direction string token properly
                saveConversation(ticket, username, body, messageId, inReplyTo, "OUTGOING");
                ticket.setLastMessageId(messageId);
                ticketRepository.save(ticket);
                log.info("SENT MAIL TRACKED");
            }
        } catch (Exception e) {
            log.error("Error processing sent message", e);
        }
    }

    private Optional<Ticket> findExistingTicket(String subject, String inReplyTo) {
        if (subject == null || subject.isBlank()) {
            return Optional.empty();
        }

        Pattern pattern = Pattern.compile("\\[?(TKT-\\d+)\\]?", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(subject);

        if (matcher.find()) {
            String ticketNumber = matcher.group(1).toUpperCase().trim();
            return ticketRepository.findByTicketNumber(ticketNumber);
        }

        if (inReplyTo != null) {
            Optional<Ticket> ticket = ticketRepository.findByOriginalMessageId(inReplyTo);
            if (ticket.isPresent()) return ticket;
            return ticketRepository.findByLastMessageId(inReplyTo);
        }
        return Optional.empty();
    }

    private String extractText(Part part) throws Exception {
        if (part.isMimeType("text/plain")) {
            Object content = part.getContent();
            return content != null ? content.toString() : "";
        }
        if (part.isMimeType("text/html")) {
            String html = (String) part.getContent();
            return html.replaceAll("<[^>]*>", "");
        }
        if (part.isMimeType("multipart/*")) {
            Multipart multipart = (Multipart) part.getContent();
            for (int i = 0; i < multipart.getCount(); i++) {
                BodyPart bodyPart = multipart.getBodyPart(i);

                // ✅ CRITICAL BUG SHIELD: Do not attempt to process attachments as text body content!
                if (Part.ATTACHMENT.equalsIgnoreCase(bodyPart.getDisposition())) {
                    continue;
                }

                String text = extractText(bodyPart);
                if (text != null && !text.isBlank()) {
                    return text;
                }
            }
        }
        return "";
    }
}