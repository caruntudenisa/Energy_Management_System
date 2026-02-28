package ro.tuc.ds2020.authservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.tuc.ds2020.authservice.model.UserCredential;

import java.util.Optional;

public interface AuthRepository extends JpaRepository<UserCredential, Long> {
    Optional<UserCredential> findByUsername(String username); //cauta user-ul dupa username
    //in baza de date cauta user-ul dupa username
}
