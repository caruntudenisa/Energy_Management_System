package ro.tuc.ds2020.monitoringservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ro.tuc.ds2020.monitoringservice.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
}
