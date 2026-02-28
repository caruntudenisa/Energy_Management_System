package ro.tuc.ds2020.monitoringservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ro.tuc.ds2020.monitoringservice.model.MonitoredValue;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MonitoredValueRepository extends JpaRepository<MonitoredValue, Long> {
    List<MonitoredValue> findByDeviceIdAndTimestampBetween(Long deviceId, LocalDateTime start, LocalDateTime end);
}
