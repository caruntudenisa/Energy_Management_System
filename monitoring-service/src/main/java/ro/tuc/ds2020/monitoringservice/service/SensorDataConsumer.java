package ro.tuc.ds2020.monitoringservice.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import ro.tuc.ds2020.monitoringservice.model.HourlyConsumption;
import ro.tuc.ds2020.monitoringservice.model.MonitoredValue;
import ro.tuc.ds2020.monitoringservice.repository.DeviceRepository;
import ro.tuc.ds2020.monitoringservice.repository.HourlyConsumptionRepository;
import ro.tuc.ds2020.monitoringservice.repository.MonitoredValueRepository;



@Service
public class SensorDataConsumer {

    private final MonitoredValueRepository monitoredValueRepository;
    private final HourlyConsumptionRepository hourlyConsumptionRepository;
    private final DeviceRepository deviceRepository;
    private final ObjectMapper objectMapper;
    private final org.springframework.amqp.rabbit.core.RabbitTemplate rabbitTemplate;

    @Autowired
    public SensorDataConsumer(MonitoredValueRepository monitoredValueRepository,
                              HourlyConsumptionRepository hourlyConsumptionRepository,
                              DeviceRepository deviceRepository,
                              org.springframework.amqp.rabbit.core.RabbitTemplate rabbitTemplate) {
        this.monitoredValueRepository = monitoredValueRepository;
        this.hourlyConsumptionRepository = hourlyConsumptionRepository;
        this.deviceRepository = deviceRepository;
        this.objectMapper = new ObjectMapper();
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = "${queue.name:sensor_data_queue}")
    public void consumeMessage(String message) {
        try {

            Map<String, Object> data = objectMapper.readValue(message, Map.class);
            
            Long deviceId = ((Number) data.get("device_id")).longValue();
            Double measurementValue = ((Number) data.get("measurement_value")).doubleValue();
            long timestampLong = ((Number) data.get("timestamp")).longValue();
            
            LocalDateTime timestamp = java.time.Instant.ofEpochMilli(timestampLong)
                                    .atZone(java.time.ZoneId.systemDefault())
                                    .toLocalDateTime();


            MonitoredValue monitoredValue = new MonitoredValue();
            monitoredValue.setDeviceId(deviceId);
            monitoredValue.setMeasurementValue(measurementValue);
            monitoredValue.setTimestamp(timestamp);
            monitoredValueRepository.save(monitoredValue);
            

            LocalDateTime hourStart = timestamp.withMinute(0).withSecond(0).withNano(0);
            

            List<HourlyConsumption> existing = hourlyConsumptionRepository.findByDeviceId(deviceId);
            HourlyConsumption hourly = existing.stream()
                    .filter(h -> h.getTimestamp().equals(hourStart))
                    .findFirst()
                    .orElse(new HourlyConsumption(null, deviceId, hourStart, 0.0));
            
            hourly.setTotalConsumption(hourly.getTotalConsumption() + measurementValue);
            hourlyConsumptionRepository.save(hourly);
            

            deviceRepository.findById(deviceId).ifPresent(device -> {
                if (device.getMaxHourlyEnergyConsumption() != null && hourly.getTotalConsumption() > device.getMaxHourlyEnergyConsumption()) {
                    System.out.println("WARNING: Device " + deviceId + " exceeded max hourly consumption! Current: " + hourly.getTotalConsumption() + ", Max: " + device.getMaxHourlyEnergyConsumption());
                    
                    ro.tuc.ds2020.monitoringservice.dto.OverconsumptionDTO alert = new ro.tuc.ds2020.monitoringservice.dto.OverconsumptionDTO(
                            timestampLong,
                            String.valueOf(deviceId),
                            measurementValue,
                            device.getMaxHourlyEnergyConsumption()
                    );
                    rabbitTemplate.convertAndSend("overconsumption_queue", alert);
                }
            });
            
            System.out.println("Processed value: " + measurementValue + " for device: " + deviceId + " at " + timestamp);
            
        } catch (Exception e) {
            System.err.println("Error processing message: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
