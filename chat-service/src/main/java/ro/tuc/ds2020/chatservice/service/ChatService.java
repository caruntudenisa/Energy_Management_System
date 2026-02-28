package ro.tuc.ds2020.chatservice.service;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import ro.tuc.ds2020.chatservice.config.RabbitMQConfig;
import ro.tuc.ds2020.chatservice.dto.ChatMessageDTO;
import ro.tuc.ds2020.chatservice.entity.ChatMessage;
import ro.tuc.ds2020.chatservice.repository.ChatMessageRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final RabbitTemplate rabbitTemplate;

    public ChatService(ChatMessageRepository chatMessageRepository, RabbitTemplate rabbitTemplate) {
        this.chatMessageRepository = chatMessageRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    public void processMessage(ChatMessageDTO messageDTO) {
        // 1. salvez mesajul in baza de date
        ChatMessage message = new ChatMessage();
        message.setSenderId(messageDTO.getSenderId());
        message.setReceiverId(messageDTO.getReceiverId());
        message.setContent(messageDTO.getContent());
        message.setTimestamp(System.currentTimeMillis());
        message.setRead(false);
        chatMessageRepository.save(message);

        // 2. verific regulile (daca destinatarul e ADMIN, inseamna ca e mesaj de la client)
        if ("ADMIN".equals(messageDTO.getReceiverId())) {
            String reply = checkRules(messageDTO.getContent());
            if (reply != null) {
                // raspund automat daca am gasit o regula
                sendReply(messageDTO.getSenderId(), reply);
            } else {
                // trimit la admin in topic (nu avem topic separat de admin aici, dar il marcam)
                messageDTO.setReceiverId("ADMIN"); 
                rabbitTemplate.convertAndSend(RabbitMQConfig.CHAT_REPLIES_QUEUE, messageDTO);
            }
        } else {
            // daca destinatarul NU e admin, inseamna ca adminul a raspuns unui user
            // trimit la user (prin rabbitmq catre communication service)
            rabbitTemplate.convertAndSend(RabbitMQConfig.CHAT_REPLIES_QUEUE, messageDTO);
        }
    }

    private void sendReply(String receiverId, String content) {
        ChatMessageDTO replyDTO = new ChatMessageDTO();
        replyDTO.setSenderId("ADMIN"); // robotul se da drept admin
        replyDTO.setReceiverId(receiverId);
        replyDTO.setContent(content);
        replyDTO.setTimestamp(System.currentTimeMillis());
        replyDTO.setRead(false);

        // salvez raspunsul in baza de date
        ChatMessage reply = new ChatMessage();
        reply.setSenderId("ADMIN");
        reply.setReceiverId(receiverId);
        reply.setContent(content);
        reply.setTimestamp(System.currentTimeMillis());
        reply.setRead(false);
        chatMessageRepository.save(reply);

        // trimit pe coada de rabbit
        rabbitTemplate.convertAndSend(RabbitMQConfig.CHAT_REPLIES_QUEUE, replyDTO);
    }

    private String checkRules(String content) {
        String lowerContent = content.toLowerCase();
        // verific daca mesajul contine cuvinte cheie
        if (lowerContent.contains("hello") || lowerContent.contains("hi")) {
            return "Hello! How can I help you with your energy consumption?";
        }
        if (lowerContent.contains("bill") || lowerContent.contains("cost")) {
            return "You can view your billing details in the dashboard.";
        }
        if (lowerContent.contains("device")) {
            return "You can manage your devices in the 'My Devices' section.";
        }
        if (lowerContent.contains("alert") || lowerContent.contains("warning")) {
            return "Alerts are generated automatically when consumption exceeds the limit.";
        }
        if (lowerContent.contains("contact")) {
            return "You can contact support at support@energy.com.";
        }
        if (lowerContent.contains("bye")) {
            return "Goodbye! Have a nice day.";
        }
        if (lowerContent.contains("peak")) {
            return "Peak hours are typically between 6 PM and 9 PM.";
        }
        if (lowerContent.contains("save")) {
            return "To save energy, try turning off devices when not in use.";
        }
        if (lowerContent.contains("solar")) {
            return "We support solar panel integration. Check the settings.";
        }
        if (lowerContent.contains("history")) {
            return "You can view your consumption history in the charts.";
        }
        // nicio regula gasita
        return null;
    }

    public List<String> getAdminConversations() {
        // iau toti userii care au trimis mesaje la admin
        List<String> senders = chatMessageRepository.findAll().stream()
                .filter(m -> "ADMIN".equals(m.getReceiverId()))
                .map(ChatMessage::getSenderId)
                .distinct()
                .collect(Collectors.toList());
        return senders;
    }

    public List<ChatMessageDTO> getChatHistory(String userId) {
        // iau mesajele trimise de user catre admin si invers
        List<ChatMessage> messages = chatMessageRepository.findBySenderIdAndReceiverId(userId, "ADMIN");
        messages.addAll(chatMessageRepository.findBySenderIdAndReceiverId("ADMIN", userId));
        
        // le sortez dupa timp
        messages.sort((m1, m2) -> Long.compare(m1.getTimestamp(), m2.getTimestamp()));

        return messages.stream().map(m -> new ChatMessageDTO(
                m.getSenderId(),
                m.getReceiverId(),
                m.getContent(),
                m.getTimestamp(),
                m.isRead()
        )).collect(Collectors.toList());
    }
}
