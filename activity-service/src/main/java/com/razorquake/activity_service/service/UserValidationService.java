package com.razorquake.activity_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
@RequiredArgsConstructor
public class UserValidationService {
    private final WebClient userServiceWebClient;

    public boolean validateUser(String userId) {
        try {
            return Boolean.TRUE.equals(userServiceWebClient.get()
                    .uri("/api/v1/users/{userId}/validate", userId)
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .block());
        } catch (WebClientResponseException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND)
                throw new RuntimeException("User not found: " + userId);
            else if (e.getStatusCode() == HttpStatus.INTERNAL_SERVER_ERROR)
                throw new RuntimeException("User service is unavailable");
            else if (e.getStatusCode() == HttpStatus.BAD_REQUEST)
                throw new RuntimeException("Invalid user ID: " + userId);
            else if (e.getStatusCode() == HttpStatus.UNAUTHORIZED)
                throw new RuntimeException("Unauthorized access to user service");
            else if (e.getStatusCode() == HttpStatus.FORBIDDEN)
                throw new RuntimeException("Forbidden access to user service");
            else
                throw new RuntimeException("Error validating user: " + e.getMessage());
        }
    }
}
