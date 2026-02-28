package ro.tuc.ds2020.monitoringservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ro.tuc.ds2020.monitoringservice.model.HourlyConsumption;

import java.util.List;

@Repository
public interface HourlyConsumptionRepository extends JpaRepository<HourlyConsumption, Long> {
    List<HourlyConsumption> findByDeviceId(Long deviceId);
}
