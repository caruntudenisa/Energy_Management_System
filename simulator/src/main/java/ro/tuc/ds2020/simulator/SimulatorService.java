package ro.tuc.ds2020.simulator;

import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.opencsv.CSVReader;

@Service
public class SimulatorService implements CommandLineRunner {//porneste automat la inceputul aplicatiei

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Value("${simulator.device-id}")
    private Long deviceId;

    public SimulatorService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Starting Simulator for Device ID: " + deviceId);
        
        while (true) {
            try (CSVReader reader = new CSVReader(new InputStreamReader(new ClassPathResource("sensor.csv").getInputStream()))) {
                String[] line;
                while ((line = reader.readNext()) != null) {
                    Double measurementValue = Double.parseDouble(line[0]);
                    
                    Map<String, Object> message = new HashMap<>();
                    message.put("timestamp", System.currentTimeMillis());
                    message.put("device_id", deviceId);
                    message.put("measurement_value", measurementValue);
                    
                    String jsonMessage = objectMapper.writeValueAsString(message);
                    rabbitTemplate.convertAndSend("device_data_queue", jsonMessage);//impachetez valoarea si o trimit
                    
                    System.out.println("Sent: " + jsonMessage);
                    
                    // Sleep for 1 second to simulate time passing
                    Thread.sleep(1000); 
                }
            } catch (Exception e) {
                e.printStackTrace();
                Thread.sleep(5000); // Wait a bit before retrying if error
            }
        }
    }
}
