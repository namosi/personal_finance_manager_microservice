package manager.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import feign.FeignException;
import manager.client.UserServiceClient;
import manager.dto.UserDTO;
import manager.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserProfileService {

    private final UserServiceClient userServiceClient;

    public UserProfileService(UserServiceClient userServiceClient) {
        this.userServiceClient = userServiceClient;
    }

    @Retry(name = "userService")
    @CircuitBreaker(name = "userService", fallbackMethod = "getUserByIdFallback")
    public UserDTO getUserById(Long userId) {
        return userServiceClient.getUserById(userId);
    }

    @SuppressWarnings("unused")
    public UserDTO getUserByIdFallback(Long userId, Throwable throwable) {
        if (throwable instanceof FeignException.NotFound) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }

        UserDTO fallback = new UserDTO();
        fallback.setId(userId);
        fallback.setName("User details unavailable");
        fallback.setFallbackApplied(true);
        fallback.setStatusMessage("Fallback returned because user-service is unavailable: "
                + throwable.getClass().getSimpleName());
        return fallback;
    }

    public UserDTO getRequiredUser(Long userId) {
        return getUserById(userId);
    }
}
