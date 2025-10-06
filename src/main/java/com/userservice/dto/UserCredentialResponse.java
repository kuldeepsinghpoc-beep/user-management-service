package com.userservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "User credential response for internal service authentication")
public class UserCredentialResponse {

    @Schema(description = "User ID", example = "1")
    private Long id;

    @Schema(description = "Username", example = "john_doe")
    private String username;

    @Schema(description = "Email", example = "john.doe@example.com")
    private String email;

    @Schema(description = "Password hash for authentication verification")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String passwordHash;

    @Schema(description = "Account active status", example = "true")
    private Boolean isActive;

    @Schema(description = "Account enabled status", example = "true")
    private Boolean isEnabled;

    @Schema(description = "Account non-expired status", example = "true")
    private Boolean isAccountNonExpired;

    @Schema(description = "Credentials non-expired status", example = "true")
    private Boolean isCredentialsNonExpired;

    @Schema(description = "Account non-locked status", example = "true")
    private Boolean isAccountNonLocked;

    @Schema(description = "Email verified status", example = "true")
    private Boolean isEmailVerified;

    @Schema(description = "Failed login attempts count", example = "0")
    private Integer failedLoginAttempts;
}