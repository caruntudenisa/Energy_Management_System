package ro.tuc.ds2020.chatservice.service;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import ro.tuc.ds2020.chatservice.config.RabbitMQConfig;
import ro.tuc.ds2020.chatservice.dto.ChatMessageDTO;

@Service
public class ChatListener {

    private final ChatService chatService;

    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    public ChatListener(ChatService chatService, com.fasterxml.jackson.databind.ObjectMapper objectMapper) {
        this.chatService = chatService;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitMQConfig.CHAT_MESSAGES_QUEUE, containerFactory = "jsonRabbitListenerContainerFactory")
    public void consumeMessage(org.springframework.amqp.core.Message message) {
        try {
            ChatMessageDTO chatMessageDTO = objectMapper.readValue(message.getBody(), ChatMessageDTO.class);
            System.out.println("Received chat message: " + chatMessageDTO);
            
            chatService.processMessage(chatMessageDTO);
        } catch (Exception e) {
            System.err.println("Error converting message: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
