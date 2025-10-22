package com.razorquake.user_service.service;

import com.razorquake.user_service.dto.RegisterRequest;
import com.razorquake.user_service.dto.UserResponse;
import com.razorquake.user_service.model.User;
import com.razorquake.user_service.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository repository;

    public UserResponse register(@Valid RegisterRequest request) {
        if (repository.existsByEmail(request.getEmail())){
            User existingUser = repository.findByEmail(request.getEmail());
            return getUserResponse(existingUser);
        }
        User user = new User();
        user.setKeycloakId(request.getKeycloakId());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        User savedUsed = repository.save(user);
        return getUserResponse(savedUsed);
    }

    private static UserResponse getUserResponse(User savedUsed) {
        UserResponse userResponse = new UserResponse();
        userResponse.setId(savedUsed.getId());
        userResponse.setKeycloakId(savedUsed.getKeycloakId());
        userResponse.setEmail(savedUsed.getEmail());
        userResponse.setPassword(savedUsed.getPassword());
        userResponse.setFirstName(savedUsed.getFirstName());
        userResponse.setLastName(savedUsed.getLastName());
        userResponse.setCreatedAt(savedUsed.getCreatedAt());
        userResponse.setUpdatedAt(savedUsed.getUpdatedAt());
        return userResponse;
    }

    public UserResponse getUserProfile(String userId) {
        User user = repository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        return getUserResponse(user);
    }

    public Boolean existsByUserId(String userId) {
        return repository.existsByKeycloakId(userId);
    }
}
