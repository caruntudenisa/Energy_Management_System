package ro.tuc.ds2020.deviceservice.model;

import jakarta.persistence.*;

@Entity
@Table(name = "devices")
public class Device {

    public Device() {}

    public Device(Long id, String name, String description, String address, Double maxHourlyEnergyConsumption, Long userId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.address = address;
        this.maxHourlyEnergyConsumption = maxHourlyEnergyConsumption;
        this.userId = userId;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private String address;

    @Column(name = "max_hourly_energy_consumption", nullable = false)
    private Double maxHourlyEnergyConsumption; //adaug consum maxim pe ora

    @Column(name = "user_id")
    private Long userId; // legatura cu userul, stiu al cui e device-ul

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public Double getMaxHourlyEnergyConsumption() { return maxHourlyEnergyConsumption; }
    public void setMaxHourlyEnergyConsumption(Double maxHourlyEnergyConsumption) { this.maxHourlyEnergyConsumption = maxHourlyEnergyConsumption; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}
