package com.userservice.controller;

import com.userservice.dto.*;
import com.userservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * User Management Controller
 * Handles all user-related operations as per the requirements specification
 */
@RestController
@RequestMapping("/users")
@Tag(name = "User Management", description = "User management APIs")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    // Public Endpoints

    @PostMapping("/register")
    @Operation(summary = "User registration", description = "New user registration with validation")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "User registered successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "409", description = "Username or email already exists")
    })
    public ResponseEntity<UserRegistrationResponse> registerUser(@Valid @RequestBody UserRegistrationRequest request) {
        logger.info("User registration request received for username: {}", request.getUsername());
        
        UserRegistrationResponse response = userService.createUser(request);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/password-reset/request")
    @Operation(summary = "Password reset request", description = "Password reset initiation")
    @ApiResponse(responseCode = "200", description = "Password reset request processed")
    public ResponseEntity<String> requestPasswordReset(@Valid @RequestBody PasswordResetRequest request) {
        logger.info("Password reset request for: {}", request.getUsernameOrEmail());
        
        // Password reset logic would be implemented here
        // For now, just return success response
        
        return ResponseEntity.ok("Password reset instructions sent to your email (if account exists)");
    }

    @PostMapping("/password-reset/confirm")
    @Operation(summary = "Password reset confirmation", description = "Password reset confirmation with token")
    @ApiResponse(responseCode = "200", description = "Password reset successful")
    public ResponseEntity<String> confirmPasswordReset(@RequestParam String token, 
                                                      @RequestParam String newPassword) {
        logger.info("Password reset confirmation with token");
        
        // Password reset confirmation logic would be implemented here
        
        return ResponseEntity.ok("Password reset successful");
    }

    // Protected Endpoints (would require external authentication)

    @GetMapping("/profile")
    @Operation(summary = "Current user profile", description = "Get current user profile")
    @ApiResponse(responseCode = "200", description = "Profile retrieved successfully")
    public ResponseEntity<UserResponse> getCurrentUserProfile(@RequestHeader(value = "X-User-ID") Long userId) {
        logger.info("Get current user profile request for user: {}", userId);
        
        UserResponse userResponse = userService.getUserById(userId);
        
        return ResponseEntity.ok(userResponse);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Get user details by ID")
    @ApiResponse(responseCode = "200", description = "User retrieved successfully")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id,
                                                    @RequestHeader(value = "X-User-ID") Long currentUserId,
                                                    @RequestHeader(value = "X-User-Roles", required = false) String roles) {
        logger.info("Get user by ID request for ID: {} by user: {}", id, currentUserId);
        
        // Simple authorization check - user can access their own profile or admin can access any
        if (!id.equals(currentUserId) && (roles == null || !roles.contains("ADMIN"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        UserResponse userResponse = userService.getUserById(id);
        
        return ResponseEntity.ok(userResponse);
    }

    @GetMapping("/profile/{id}")
    @Operation(summary = "Get user profile by ID", description = "User profile retrieval")
    @ApiResponse(responseCode = "200", description = "Profile retrieved successfully")
    public ResponseEntity<UserResponse> getUserProfile(@PathVariable Long id,
                                                      @RequestHeader(value = "X-User-ID") Long currentUserId,
                                                      @RequestHeader(value = "X-User-Roles", required = false) String roles) {
        logger.info("Get user profile request for ID: {} by user: {}", id, currentUserId);
        
        // Simple authorization check - user can access their own profile or admin can access any
        if (!id.equals(currentUserId) && (roles == null || !roles.contains("ADMIN"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        UserResponse userResponse = userService.getUserById(id);
        
        return ResponseEntity.ok(userResponse);
    }

    @PutMapping("/profile/{id}")
    @Operation(summary = "Update user profile", description = "User profile update")
    @ApiResponse(responseCode = "200", description = "Profile updated successfully")
    public ResponseEntity<UserResponse> updateUserProfile(@PathVariable Long id,
                                                         @Valid @RequestBody UserUpdateRequest request,
                                                         @RequestHeader(value = "X-User-ID") Long currentUserId,
                                                         @RequestHeader(value = "X-User-Roles", required = false) String roles) {
        logger.info("Update user profile request for ID: {} by user: {}", id, currentUserId);
        
        // Authorization check
        if (!id.equals(currentUserId) && (roles == null || !roles.contains("ADMIN"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        UserResponse userResponse = userService.updateUser(id, request, currentUserId.toString());
        
        return ResponseEntity.ok(userResponse);
    }

    @PutMapping("/{id}/password")
    @Operation(summary = "Change password", description = "Password change operation")
    @ApiResponse(responseCode = "200", description = "Password changed successfully")
    public ResponseEntity<String> changePassword(@PathVariable Long id,
                                                @Valid @RequestBody PasswordChangeRequest request,
                                                @RequestHeader(value = "X-User-ID") Long currentUserId) {
        logger.info("Change password request for user ID: {} by user: {}", id, currentUserId);
        
        // Only allow users to change their own password
        if (!id.equals(currentUserId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        userService.changePassword(id, request);
        
        return ResponseEntity.ok("Password changed successfully");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user account", description = "User account deactivation")
    @ApiResponse(responseCode = "200", description = "Account deactivated successfully")
    public ResponseEntity<String> deleteUser(@PathVariable Long id,
                                            @RequestHeader(value = "X-User-ID") Long currentUserId,
                                            @RequestHeader(value = "X-User-Roles", required = false) String roles) {
        logger.info("Delete user request for ID: {} by user: {}", id, currentUserId);
        
        // Authorization check - only admin or self
        if (!id.equals(currentUserId) && (roles == null || !roles.contains("ADMIN"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        userService.deactivateUser(id, currentUserId);
        
        return ResponseEntity.ok("User account deactivated successfully");
    }

    @GetMapping
    @Operation(summary = "List users", description = "User listing with pagination and filtering")
    @ApiResponse(responseCode = "200", description = "Users retrieved successfully")
    public ResponseEntity<Page<UserSummaryResponse>> getAllUsers(Pageable pageable,
                                                                @RequestHeader(value = "X-User-Roles") String roles) {
        logger.info("Get all users request");
        
        // Admin only
        if (!roles.contains("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        Page<UserResponse> users = userService.getAllUsers(pageable);
        Page<UserSummaryResponse> userSummaries = users.map(this::convertToSummary);
        
        return ResponseEntity.ok(userSummaries);
    }

    @PutMapping("/{id}/activate")
    @Operation(summary = "Activate user account", description = "User account activation")
    @ApiResponse(responseCode = "200", description = "Account activated successfully")
    public ResponseEntity<String> activateUser(@PathVariable Long id,
                                              @RequestHeader(value = "X-User-ID") Long adminUserId,
                                              @RequestHeader(value = "X-User-Roles") String roles) {
        logger.info("Activate user request for ID: {} by admin: {}", id, adminUserId);
        
        // Admin only
        if (!roles.contains("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        userService.activateUser(id, adminUserId);
        
        return ResponseEntity.ok("User account activated successfully");
    }

    @PutMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate user account", description = "User account deactivation")
    @ApiResponse(responseCode = "200", description = "Account deactivated successfully")
    public ResponseEntity<String> deactivateUser(@PathVariable Long id,
                                                @RequestHeader(value = "X-User-ID") Long adminUserId,
                                                @RequestHeader(value = "X-User-Roles") String roles) {
        logger.info("Deactivate user request for ID: {} by admin: {}", id, adminUserId);
        
        // Admin only
        if (!roles.contains("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        userService.deactivateUser(id, adminUserId);
        
        return ResponseEntity.ok("User account deactivated successfully");
    }

    @GetMapping("/search")
    @Operation(summary = "Search users", description = "Search users by criteria")
    @ApiResponse(responseCode = "200", description = "Search completed successfully")
    public ResponseEntity<Page<UserSummaryResponse>> searchUsers(@RequestParam String searchTerm,
                                                                Pageable pageable,
                                                                @RequestHeader(value = "X-User-Roles") String roles) {
        logger.info("Search users request with term: {}", searchTerm);
        
        // Admin only
        if (!roles.contains("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        Page<UserResponse> users = userService.searchUsers(searchTerm, pageable);
        Page<UserSummaryResponse> userSummaries = users.map(this::convertToSummary);
        
        return ResponseEntity.ok(userSummaries);
    }

    // Helper method to convert UserResponse to UserSummaryResponse
    private UserSummaryResponse convertToSummary(UserResponse user) {
        return UserSummaryResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .isActive(user.getIsActive())
                .isEmailVerified(user.getIsEmailVerified())
                .createdAt(user.getCreatedAt())
                .lastLogin(user.getLastLoginAt())
                .build();
    }
}