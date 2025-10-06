package com.userservice.controller;

import com.userservice.dto.UserCredentialResponse;
import com.userservice.dto.UserResponse;
import com.userservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Internal User Controller
 * For service-to-service communication within the microservices ecosystem
 */
@RestController
@RequestMapping("/internal/users")
@Tag(name = "Internal User APIs", description = "Internal service-to-service APIs")
public class InternalUserController {

    private static final Logger logger = LoggerFactory.getLogger(InternalUserController.class);

    @Autowired
    private UserService userService;

    @GetMapping("/by-username/{username}")
    @Operation(summary = "Get user by username", description = "Internal API to get user by username")
    @ApiResponse(responseCode = "200", description = "User found")
    public ResponseEntity<UserResponse> getUserByUsername(@PathVariable String username) {
        logger.info("Internal request: Get user by username: {}", username);
        
        UserResponse userResponse = userService.getUserByUsername(username);
        
        return ResponseEntity.ok(userResponse);
    }

    @GetMapping("/by-email/{email}")
    @Operation(summary = "Get user by email", description = "Internal API to get user by email")
    @ApiResponse(responseCode = "200", description = "User found")
    public ResponseEntity<UserResponse> getUserByEmail(@PathVariable String email) {
        logger.info("Internal request: Get user by email: {}", email);
        
        UserResponse userResponse = userService.getUserByEmail(email);
        
        return ResponseEntity.ok(userResponse);
    }

    @GetMapping("/{id}/credentials")
    @Operation(summary = "Get user credentials", description = "Internal API to get user credentials for authentication")
    @ApiResponse(responseCode = "200", description = "Credentials retrieved")
    public ResponseEntity<UserCredentialResponse> getUserCredentials(@PathVariable Long id) {
        logger.info("Internal request: Get credentials for user ID: {}", id);
        
        UserCredentialResponse credentials = userService.getUserCredentials(id);
        
        return ResponseEntity.ok(credentials);
    }

    @GetMapping("/validate-user/{usernameOrEmail}")
    @Operation(summary = "Validate user exists", description = "Internal API to validate if user exists")
    @ApiResponse(responseCode = "200", description = "User validation result")
    public ResponseEntity<Boolean> validateUserExists(@PathVariable String usernameOrEmail) {
        logger.info("Internal request: Validate user exists: {}", usernameOrEmail);
        
        boolean exists = userService.userExists(usernameOrEmail);
        
        return ResponseEntity.ok(exists);
    }

    @PutMapping("/{id}/last-login")
    @Operation(summary = "Update last login", description = "Internal API to update user's last login timestamp")
    @ApiResponse(responseCode = "200", description = "Last login updated")
    public ResponseEntity<String> updateLastLogin(@PathVariable Long id) {
        logger.info("Internal request: Update last login for user ID: {}", id);
        
        userService.updateLastLogin(id);
        
        return ResponseEntity.ok("Last login updated successfully");
    }

    @PutMapping("/{id}/email-verified")
    @Operation(summary = "Mark email as verified", description = "Internal API to mark user's email as verified")
    @ApiResponse(responseCode = "200", description = "Email verification status updated")
    public ResponseEntity<String> markEmailAsVerified(@PathVariable Long id) {
        logger.info("Internal request: Mark email as verified for user ID: {}", id);
        
        userService.markEmailAsVerified(id);
        
        return ResponseEntity.ok("Email marked as verified successfully");
    }

    @PutMapping("/{id}/failed-login-attempts")
    @Operation(summary = "Update failed login attempts", description = "Internal API to update failed login attempts")
    @ApiResponse(responseCode = "200", description = "Failed login attempts updated")
    public ResponseEntity<String> updateFailedLoginAttempts(@PathVariable Long id, @RequestParam int attempts) {
        logger.info("Internal request: Update failed login attempts for user ID: {} to {}", id, attempts);
        
        userService.updateFailedLoginAttempts(id, attempts);
        
        return ResponseEntity.ok("Failed login attempts updated successfully");
    }

    @GetMapping("/validate")
    @Operation(summary = "Validate user credentials", description = "Internal API to validate user credentials")
    @ApiResponse(responseCode = "200", description = "Validation result returned")
    public ResponseEntity<Boolean> validateUser(@RequestParam String username, @RequestParam String password) {
        logger.info("Internal request: Validate credentials for username: {}", username);
        
        try {
            boolean isValid = userService.validateUserCredentials(username, password);
            return ResponseEntity.ok(isValid);
        } catch (Exception e) {
            logger.error("Error validating user credentials: {}", e.getMessage());
            return ResponseEntity.ok(false);
        }
    }
}