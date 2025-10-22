package com.gateway.api_gateway.user;

import com.gateway.api_gateway.dto.RegisterRequest;
import com.gateway.api_gateway.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class UserService {
    private final WebClient userServiceWebClient;

    public Mono<Boolean> validateUser(String userId) {
        return userServiceWebClient.get()
                .uri("/api/v1/users/{userId}/validate", userId)
                .retrieve()
                .bodyToMono(Boolean.class)
                .onErrorResume(WebClientResponseException.class, e -> {
                    if (e.getStatusCode() == HttpStatus.NOT_FOUND)
                        return Mono.error(new RuntimeException("User not found: " + userId));
                    else if (e.getStatusCode() == HttpStatus.BAD_REQUEST)
                        return Mono.error(new RuntimeException("Invalid user ID: " + userId));
                    else if (e.getStatusCode() == HttpStatus.UNAUTHORIZED)
                        return Mono.error(new RuntimeException("Unauthorized access to user service"));
                    else if (e.getStatusCode() == HttpStatus.FORBIDDEN)
                        return Mono.error(new RuntimeException("Forbidden access to user service"));
                    else
                        return Mono.error(new RuntimeException("Error validating user: " + e.getMessage()));
                });
    }

    public Mono<UserResponse> registerUser(RegisterRequest registerRequest) {
        return userServiceWebClient.post()
                .uri("/api/v1/users/register")
                .bodyValue(registerRequest)
                .retrieve()
                .bodyToMono(UserResponse.class)
                .onErrorResume(WebClientResponseException.class, e -> {
                    if (e.getStatusCode() == HttpStatus.BAD_REQUEST)
                        return Mono.error(new RuntimeException("Invalid registration request: " + e.getMessage()));
                    else if (e.getStatusCode() == HttpStatus.INTERNAL_SERVER_ERROR)
                        return Mono.error(new RuntimeException("Internal server error while registering user"));
                    else
                        return Mono.error(new RuntimeException("Error registering user: " + e.getMessage()));
                });
    }
}
