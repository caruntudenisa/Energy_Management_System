package ro.tuc.ds2020.authservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import ro.tuc.ds2020.authservice.model.UserCredential;
import ro.tuc.ds2020.authservice.repository.AuthRepository;
import ro.tuc.ds2020.authservice.security.JwtUtils;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final RestTemplate restTemplate;

    @Value("${user-service.url}")
    private String userServiceUrl;

    @Autowired
    public AuthService(AuthRepository authRepository, PasswordEncoder passwordEncoder, JwtUtils jwtUtils, RestTemplate restTemplate) {
        this.authRepository = authRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
        this.restTemplate = restTemplate;
    }

    public String register(String username, String password, String role) {
        if (authRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        UserCredential credential = new UserCredential();
        credential.setUsername(username);
        credential.setPassword(passwordEncoder.encode(password));
        credential.setRole(role);
        authRepository.save(credential);


        try {
            Map<String, Object> userPayload = new HashMap<>();
            userPayload.put("username", username);
            userPayload.put("password", password);
            userPayload.put("role", role);
            
            restTemplate.postForObject(userServiceUrl + "/users", userPayload, Object.class);
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            authRepository.delete(credential);
            throw new RuntimeException("User service error: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            authRepository.delete(credential);
            throw new RuntimeException("Failed to create user profile: " + e.getMessage());
        }

        return "User registered successfully";
    }

    public String updateUser(String oldUsername, String newUsername, String password, String role) {
        UserCredential credential = authRepository.findByUsername(oldUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        credential.setUsername(newUsername);
        if (password != null && !password.isEmpty()) {
            credential.setPassword(passwordEncoder.encode(password));
        }
        credential.setRole(role);
        authRepository.save(credential);

        try {
            // Get user ID from user-service first
            Map<String, Object> userMap = restTemplate.getForObject(userServiceUrl + "/users/username/" + oldUsername, Map.class);
            if (userMap != null && userMap.containsKey("id")) {
                Long userId = ((Number) userMap.get("id")).longValue();
                
                Map<String, Object> userPayload = new HashMap<>();
                userPayload.put("username", newUsername);
                userPayload.put("password", password);
                userPayload.put("role", role);
                
                restTemplate.put(userServiceUrl + "/users/" + userId, userPayload);
            }
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            throw new RuntimeException("User service error: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            throw new RuntimeException("Failed to update user profile: " + e.getMessage());
        }

        return "User updated successfully";
    }

    public void deleteUser(String username) {
        UserCredential credential = authRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        try {
            // Get user ID from user-service first
            Map<String, Object> userMap = restTemplate.getForObject(userServiceUrl + "/users/username/" + username, Map.class);
            if (userMap != null && userMap.containsKey("id")) {
                Long userId = ((Number) userMap.get("id")).longValue();
                restTemplate.delete(userServiceUrl + "/users/" + userId);
            }
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            throw new RuntimeException("User service error: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            // Log error but continue with auth deletion? 
            // Better to fail if we can't sync, but if user-service is down it's tricky.
            // For now, let's keep it strict.
            throw new RuntimeException("Failed to delete user profile: " + e.getMessage());
        }

        authRepository.delete(credential);
    }

    public Object getAllUsers() {
        try {
            return restTemplate.getForObject(userServiceUrl + "/users", Object.class);
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            throw new RuntimeException("User service error: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch users: " + e.getMessage());
        }
    }

    public String login(String username, String password) {
        UserCredential credential = authRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Invalid username or password"));

        if (!passwordEncoder.matches(password, credential.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }


        Long userId = 0L;
        try {

             Map<String, Object> userMap = restTemplate.getForObject(userServiceUrl + "/users/username/" + username, Map.class);
             if (userMap != null && userMap.containsKey("id")) {
                 userId = ((Number) userMap.get("id")).longValue();
             }
        } catch (HttpClientErrorException | HttpServerErrorException e) {
             // Log or ignore if user profile fetch fails during login
        } catch (Exception e) {
             // Log or ignore
        }

        return jwtUtils.generateToken(username, credential.getRole(), userId);
    }
}
