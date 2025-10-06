package com.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "User response DTO")
public class UserResponse {

    @Schema(description = "User ID", example = "1")
    private Long id;

    @Schema(description = "Username", example = "john_doe")
    private String username;

    @Schema(description = "Email", example = "john.doe@example.com")
    private String email;

    @Schema(description = "First name", example = "John")
    private String firstName;

    @Schema(description = "Last name", example = "Doe")
    private String lastName;

    @Schema(description = "Full name", example = "John Doe")
    private String fullName;

    @Schema(description = "Phone number", example = "+1234567890")
    private String phoneNumber;

    @Schema(description = "Date of birth", example = "1990-01-01")
    private LocalDate dateOfBirth;

    @Schema(description = "Active status", example = "true")
    private Boolean isActive;

    @Schema(description = "Email verification status", example = "true")
    private Boolean isEmailVerified;

    @Schema(description = "Last login time", example = "2023-12-01T10:30:00")
    private LocalDateTime lastLoginAt;

    @Schema(description = "Account creation time", example = "2023-01-01T10:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "Last update time", example = "2023-12-01T10:30:00")
    private LocalDateTime updatedAt;

    @Schema(description = "User roles", example = "[\"USER\", \"ADMIN\"]")
    private Set<String> roles;
}