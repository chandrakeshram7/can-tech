package com.etharaAI.team_task_manager.service;

import com.etharaAI.team_task_manager.dto.TicketDTO;
//import com.etharaAI.team_task_manager.entity.Task;
import com.etharaAI.team_task_manager.entity.Ticket;
//import com.etharaAI.team_task_manager.repository.TaskRepository;
import com.etharaAI.team_task_manager.entity.TicketConversation;
import com.etharaAI.team_task_manager.enums.TicketStatus;
import com.etharaAI.team_task_manager.repository.TicketConversationRepository;
import com.etharaAI.team_task_manager.repository.TicketRepository;
import com.etharaAI.team_task_manager.repository.UsersRepository;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.search.FlagTerm;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailReaderService {
    private final ModelMapper modelMapper;
    private final TicketMailService ticketMailService;
    private final TicketRepository ticketRepository;
    private final TicketConversationRepository ticketConversationRepository;

    @Value("${spring.mail.username}")
    private String username;

    @Value("${spring.mail.password}")
    private String password;
    private Pattern pattern;


    @Scheduled(fixedDelay = 30000)
    public void readEmails(){
        try{
            Properties properties = new Properties();
            properties.put("mail.store.protocol", "imaps");
            properties.put("mail.imap.host", "imap.gmail.com");
            properties.put("mail.imap.port", "993");

            Session session = Session.getDefaultInstance(properties);

            Store store = session.getStore("imaps");
            store.connect("imap.gmail.com", username, password);
            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_WRITE);
            readSentEmails(store);

            FlagTerm unreadFlag = new FlagTerm(new Flags(Flags.Flag.SEEN), false);
            Message[] messages = inbox.search(unreadFlag);
            log.info("Unread mail count : {}", messages.length);
            for(Message message : messages){
                MimeMessage mimeMessage = (MimeMessage) message;
                processMessage(mimeMessage);
                message.setFlag(Flags.Flag.SEEN, true);

            }
            inbox.close(false);
            store.close();
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }

    private void processMessage(MimeMessage mimeMessage){
        try{
            String subject = mimeMessage.getSubject();
            String sender = ((InternetAddress) mimeMessage.getFrom()[0]).getAddress();
            String body = extractText(mimeMessage);
            String messageId = mimeMessage.getMessageID();
            String inReplyTo = mimeMessage.getHeader("In-Reply-To", null);
            Optional<Ticket> existingTicket = findExistingTicket(subject, inReplyTo);
            if(existingTicket.isPresent()){
                appendConversation(existingTicket.get(), sender, body, messageId, inReplyTo) ;
                log.info("EXISTING TICKET UPDATED");
            }
            else {
                createNewTicket(subject, sender, body, messageId);
                log.info("NEW TICKET CREATED");
            }
        }
        catch(Exception ex){
            ex.printStackTrace();
        }
    }

    private Optional<Ticket> findExistingTicket(String subject, String inReplyTo){
        if(subject == null || subject.isBlank()) {
            return Optional.empty();
        }
        Pattern pattern =
                Pattern.compile(
                        "\\[?(TKT-\\d+)\\]?",
                        Pattern.CASE_INSENSITIVE
                );
        Matcher matcher = pattern.matcher(subject);
        if(matcher.find()){
            String ticketNumber =
                    matcher.group(1)
                            .toUpperCase()
                            .trim();
            log.info("Found the ticket with number {}", ticketNumber);
            return ticketRepository.findByTicketNumber(ticketNumber);
        }
        if(inReplyTo!=null){
            Optional<Ticket> ticket = ticketRepository.findByOriginalMessageId(inReplyTo);
            if(ticket.isPresent()){
                return ticket;
            }

            return ticketRepository.findByLastMessageId(inReplyTo);
        }
        return Optional.empty();
    }

    private void createNewTicket(String subject, String sender, String body, String messageId) throws MessagingException{
        Ticket ticket = new Ticket();
        String ticketNumber = "TKT-" + System.currentTimeMillis();
        ticket.setTicketNumber(ticketNumber);
        ticket.setSubject(subject);
        ticket.setCustomerMail(sender);
        ticket.setTicketStatus(TicketStatus.OPEN);
        ticket.setOriginalMessageId(messageId);
        ticket.setLastMessageId(messageId);
        ticket.setCreatedAt(LocalDateTime.now());
        ticketRepository.save(ticket);
        saveConversation(ticket, sender, body, messageId, null, "INCOMING");
        ticketMailService.sendAcknowledgement(ticket, messageId);
    }

    private void appendConversation(Ticket ticket, String sender, String body, String messageId, String inReplyTo){
        saveConversation(ticket, sender, body, messageId, inReplyTo, "INCOMING");
        ticket.setLastMessageId(messageId);
        ticket.setTicketStatus(TicketStatus.RE_OPENED);
        ticketRepository.save(ticket);
    }

    private void saveConversation(Ticket ticket, String sender, String body, String messageId, String inReplyTo, String direction){
        TicketConversation conversation = new TicketConversation();
        conversation.setTicketNumber(ticket.getTicketNumber());
        conversation.setSender(sender);
        conversation.setMessage(body);
        conversation.setMessageId(messageId);
        conversation.setInReplyTo(inReplyTo);
        conversation.setCreatedAt(LocalDateTime.now());
        ticketConversationRepository.save(conversation);

    }

    private void readSentEmails(Store store) {

        try {

            Folder sentFolder =
                    store.getFolder("[Gmail]/Sent Mail");

            sentFolder.open(Folder.READ_ONLY);

            Message[] messages =
                    sentFolder.getMessages();

            System.out.println(
                    "TOTAL SENT MAILS: " +
                            messages.length
            );

            for(Message message : messages) {

                MimeMessage mimeMessage =
                        (MimeMessage) message;

                processSentMessage(mimeMessage);
            }

            sentFolder.close(false);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void processSentMessage(
            MimeMessage mimeMessage
    ) {

        try {

            String subject =
                    mimeMessage.getSubject();

            String body =
                    extractText(mimeMessage);

            String messageId =
                    mimeMessage.getMessageID();

            String inReplyTo =
                    mimeMessage.getHeader(
                            "In-Reply-To",
                            null
                    );

            Optional<Ticket> existingTicket =
                    findExistingTicket(
                            subject,
                            inReplyTo
                    );

            if(existingTicket.isPresent()) {

                Ticket ticket =
                        existingTicket.get();

                // PREVENT DUPLICATE SAVE
                boolean alreadyExists =
                        ticketConversationRepository
                                .existsByMessageId(
                                        messageId
                                );

                if(alreadyExists) {
                    return;
                }

                saveConversation(
                        ticket,
                        username,
                        body,
                        messageId,
                        inReplyTo,
                        "OUTGOING"
                );

                ticket.setLastMessageId(
                        messageId
                );

                ticketRepository.save(ticket);

                System.out.println(
                        "SENT MAIL TRACKED"
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String extractText(Part part)
            throws Exception {

        // =========================
        // PLAIN TEXT
        // =========================

        if (part.isMimeType("text/plain")) {

            Object content = part.getContent();

            return content != null
                    ? content.toString()
                    : "";
        }

        // =========================
        // HTML TEXT
        // =========================

        if (part.isMimeType("text/html")) {

            String html =
                    (String) part.getContent();

            // REMOVE HTML TAGS
            return html.replaceAll(
                    "<[^>]*>",
                    ""
            );
        }

        // =========================
        // MULTIPART
        // =========================

        if (part.isMimeType("multipart/*")) {

            Multipart multipart =
                    (Multipart) part.getContent();

            for (int i = 0;
                 i < multipart.getCount();
                 i++) {

                BodyPart bodyPart =
                        multipart.getBodyPart(i);

                // RECURSIVE CALL
                String text =
                        extractText(bodyPart);

                if (text != null &&
                        !text.isBlank()) {

                    return text;
                }
            }
        }

        return "";
    }
}
