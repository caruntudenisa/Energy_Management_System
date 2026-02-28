package ro.tuc.ds2020.userservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.tuc.ds2020.userservice.model.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> { //interfata care face legatura cu baza de date
    Optional<User> findByUsername(String username);
}

//legatura cu baza de date, caut un user dupa nume 
//genereaza interogarea sql in spate




