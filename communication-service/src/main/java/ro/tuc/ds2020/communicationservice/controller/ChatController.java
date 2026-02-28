package ro.tuc.ds2020.communicationservice.controller;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import ro.tuc.ds2020.communicationservice.config.RabbitMQConfig;
import ro.tuc.ds2020.communicationservice.dto.ChatMessageDTO;

@Controller
public class ChatController {

    private final RabbitTemplate rabbitTemplate;
    public ChatController(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @MessageMapping("/chat")
    public void sendMessage(@Payload ChatMessageDTO message) {
        System.out.println("Received chat message from WS: " + message);
        rabbitTemplate.convertAndSend(RabbitMQConfig.CHAT_MESSAGES_QUEUE, message);
    }
}
