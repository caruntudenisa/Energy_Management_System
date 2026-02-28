package ro.tuc.ds2020.deviceservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class SyncProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Autowired
    public SyncProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = new ObjectMapper();
    }

    public void sendDeviceSync(Long deviceId, Long userId, Double maxConsumption, String action) {
        try {
            Map<String, Object> message = new HashMap<>();
            message.put("entity", "DEVICE");
            message.put("action", action);
            message.put("id", deviceId);
            message.put("userId", userId);
            message.put("maxHourlyEnergyConsumption", maxConsumption);//cmpun mesajul json cu tot cu valoarea asta
            
            String jsonMessage = objectMapper.writeValueAsString(message);
            rabbitTemplate.convertAndSend("sync_queue", jsonMessage);
            System.out.println("Sent sync message: " + jsonMessage);
        } catch (Exception e) {
            System.err.println("Failed to send sync message: " + e.getMessage());
        }
    }
}
