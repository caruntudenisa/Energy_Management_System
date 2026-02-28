package ro.tuc.ds2020.deviceservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.tuc.ds2020.deviceservice.model.Device;

import java.util.List;

public interface DeviceRepository extends JpaRepository<Device, Long> {
    List<Device> findByUserId(Long userId);
}
