package ro.tuc.ds2020.communicationservice.dto;
import java.io.Serializable;

public class OverconsumptionDTO implements Serializable {
    private long timestamp;
    private String deviceId;
    private double measurementValue;
    private double limit;

    public OverconsumptionDTO() {}

    public OverconsumptionDTO(long timestamp, String deviceId, double measurementValue, double limit) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
        this.measurementValue = measurementValue;
        this.limit = limit;
    }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    public double getMeasurementValue() { return measurementValue; }
    public void setMeasurementValue(double measurementValue) { this.measurementValue = measurementValue; }
    public double getLimit() { return limit; }
    public void setLimit(double limit) { this.limit = limit; }
}
