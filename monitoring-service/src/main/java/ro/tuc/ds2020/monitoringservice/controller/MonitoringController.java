package ro.tuc.ds2020.monitoringservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import ro.tuc.ds2020.monitoringservice.model.HourlyConsumption;
import ro.tuc.ds2020.monitoringservice.repository.HourlyConsumptionRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/monitoring")
@CrossOrigin(origins = "*")
public class MonitoringController {

    private final HourlyConsumptionRepository hourlyConsumptionRepository;

    @Autowired
    public MonitoringController(HourlyConsumptionRepository hourlyConsumptionRepository) {
        this.hourlyConsumptionRepository = hourlyConsumptionRepository;
    }

    @GetMapping("/{deviceId}")
    public List<HourlyConsumption> getHourlyConsumption(
            @PathVariable Long deviceId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        

        return hourlyConsumptionRepository.findByDeviceId(deviceId).stream()
                .filter(h -> h.getTimestamp().toLocalDate().equals(date))
                .collect(Collectors.toList());
    }
}
