package ro.tuc.ds2020.monitoringservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ro.tuc.ds2020.monitoringservice.model.Device;
import ro.tuc.ds2020.monitoringservice.model.User;
import ro.tuc.ds2020.monitoringservice.repository.DeviceRepository;
import ro.tuc.ds2020.monitoringservice.repository.UserRepository;

import java.util.Map;
//aici se pregatesc datele si limitele
@Service
public class SyncConsumer {

    private final UserRepository userRepository;
    private final DeviceRepository deviceRepository;
    private final ObjectMapper objectMapper;

    @Autowired
    public SyncConsumer(UserRepository userRepository, DeviceRepository deviceRepository) {
        this.userRepository = userRepository;
        this.deviceRepository = deviceRepository;
        this.objectMapper = new ObjectMapper();
    }

    @RabbitListener(queues = "sync_queue")
    public void consumeSyncMessage(String message) {
        try {
            Map<String, Object> data = objectMapper.readValue(message, Map.class);
            String entity = (String) data.get("entity");
            String action = (String) data.get("action"); //verifica daca e user sau device si actiunea
            Long id = ((Number) data.get("id")).longValue();

            if ("USER".equals(entity)) {
                if ("CREATE".equals(action)) {
                    userRepository.save(new User(id));
                    System.out.println("Synced User Created: " + id);
                } else if ("DELETE".equals(action)) {
                    userRepository.deleteById(id);
                    System.out.println("Synced User Deleted: " + id);
                }
            } else if ("DEVICE".equals(entity)) {
                if ("CREATE".equals(action)) {
                    Long userId = ((Number) data.get("userId")).longValue();
                    Double maxConsumption = ((Number) data.get("maxHourlyEnergyConsumption")).doubleValue();//aici trimite max
                    //daca nu ar trimite aici, atunci nici sensordataconsumer nu ar putea verifica limita
                    deviceRepository.save(new Device(id, maxConsumption, userId));
                    System.out.println("Synced Device Created: " + id);
                } else if ("DELETE".equals(action)) {
                    deviceRepository.deleteById(id);
                    System.out.println("Synced Device Deleted: " + id);
                }
            }
        } catch (Exception e) {
            System.err.println("Error processing sync message: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
