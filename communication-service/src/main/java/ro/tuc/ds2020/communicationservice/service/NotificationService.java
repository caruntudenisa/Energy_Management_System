package ro.tuc.ds2020.communicationservice.service;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import ro.tuc.ds2020.communicationservice.config.RabbitMQConfig;
import ro.tuc.ds2020.communicationservice.dto.OverconsumptionDTO;

@Service
public class NotificationService {

    private final SimpMessagingTemplate template;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    public NotificationService(SimpMessagingTemplate template, com.fasterxml.jackson.databind.ObjectMapper objectMapper) {
        this.template = template;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitMQConfig.OVERCONSUMPTION_QUEUE, containerFactory = "rabbitListenerContainerFactory")
    public void consumeMessage(org.springframework.amqp.core.Message message) {
        try {
            // 1. iau mesajul din rabbit (date de la senzori)
            OverconsumptionDTO dto = objectMapper.readValue(message.getBody(), OverconsumptionDTO.class);
            System.out.println("Received overconsumption alert: " + dto);
            
            // 2. trimit alerta la frontend prin websocket (la toata lumea care asculta pe /topic/alerts)
            template.convertAndSend("/topic/alerts", dto);
        } catch (Exception e) {
            System.err.println("Error converting overconsumption message: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @RabbitListener(queues = RabbitMQConfig.CHAT_REPLIES_QUEUE, containerFactory = "rabbitListenerContainerFactory")
    public void consumeChatMessage(org.springframework.amqp.core.Message message) {
        try {
            // 1. iau raspunsul de la chat service (admin sau auto-reply)
            ro.tuc.ds2020.communicationservice.dto.ChatMessageDTO dto = objectMapper.readValue(message.getBody(), ro.tuc.ds2020.communicationservice.dto.ChatMessageDTO.class);
            System.out.println("Received chat reply: " + dto);
            
            // 2. trimit la userul SPECIFIC prin websocket
            // doar userul cu id-ul asta primeste mesajul
            template.convertAndSend("/topic/chat/" + dto.getReceiverId(), dto);
        } catch (Exception e) {
            System.err.println("Error converting chat message: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
