package ro.tuc.ds2020.monitoringservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
@Entity
@Table(name = "devices")
public class Device {
    public Device() {}

    public Device(Long id, Double maxHourlyEnergyConsumption, Long userId) {
        this.id = id;
        this.maxHourlyEnergyConsumption = maxHourlyEnergyConsumption;
        this.userId = userId;
    }
    @Id
    private Long id;
    private Double maxHourlyEnergyConsumption;
    private Long userId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Double getMaxHourlyEnergyConsumption() { return maxHourlyEnergyConsumption; }
    public void setMaxHourlyEnergyConsumption(Double maxHourlyEnergyConsumption) { this.maxHourlyEnergyConsumption = maxHourlyEnergyConsumption; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}
