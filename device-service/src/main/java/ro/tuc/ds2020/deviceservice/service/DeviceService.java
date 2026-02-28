package ro.tuc.ds2020.deviceservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ro.tuc.ds2020.deviceservice.model.Device;
import ro.tuc.ds2020.deviceservice.repository.DeviceRepository;

import java.util.List;
import java.util.Optional;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final SyncProducer syncProducer;

    @Autowired
    public DeviceService(DeviceRepository deviceRepository, SyncProducer syncProducer) {
        this.deviceRepository = deviceRepository;
        this.syncProducer = syncProducer;
    }

    public List<Device> getAllDevices() {
        return deviceRepository.findAll();
    }

    public Optional<Device> getDeviceById(Long id) {
        return deviceRepository.findById(id);
    }

    public Device createDevice(Device device) {
        Device savedDevice = deviceRepository.save(device);
        syncProducer.sendDeviceSync(savedDevice.getId(), savedDevice.getUserId(), savedDevice.getMaxHourlyEnergyConsumption(), "CREATE");
        return savedDevice;
    }

    public Device updateDevice(Long id, Device deviceDetails) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Device not found with id: " + id));

        device.setName(deviceDetails.getName());
        device.setDescription(deviceDetails.getDescription());
        device.setAddress(deviceDetails.getAddress());
        device.setMaxHourlyEnergyConsumption(deviceDetails.getMaxHourlyEnergyConsumption()); //Monitoring Serice stie si daca a fost depasita
        device.setUserId(deviceDetails.getUserId());

        return deviceRepository.save(device);
    }

    public void deleteDevice(Long id) {
        deviceRepository.deleteById(id);
        syncProducer.sendDeviceSync(id, null, null, "DELETE");
    }

    public List<Device> getDevicesByUserId(Long userId) {
        return deviceRepository.findByUserId(userId);
    }
}
