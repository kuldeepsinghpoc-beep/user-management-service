package com.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "User registration response")
public class UserRegistrationResponse {

    @Schema(description = "Registration success status", example = "true")
    private Boolean success;

    @Schema(description = "Registration message", example = "User registered successfully")
    private String message;

    @Schema(description = "User ID", example = "1")
    private Long userId;

    @Schema(description = "Username", example = "john_doe")
    private String username;

    @Schema(description = "Email", example = "john.doe@example.com")
    private String email;

    @Schema(description = "Registration timestamp", example = "2023-12-01T10:30:00")
    private LocalDateTime timestamp;

    @Schema(description = "Next steps instructions")
    private String nextSteps;

    @Schema(description = "Email verification required", example = "true")
    private Boolean emailVerificationRequired;

    public UserRegistrationResponse(String message, Long userId, String username, String email) {
        this.success = true;
        this.message = message;
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.timestamp = LocalDateTime.now();
        this.emailVerificationRequired = true;
        this.nextSteps = "Please check your email to verify your account.";
    }
}