package com.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Password reset request")
public class PasswordResetRequest {

    @NotBlank(message = "Username or email is required")
    @Schema(description = "Username or email for password reset", example = "john_doe", required = true)
    private String usernameOrEmail;

    @Schema(description = "Security question answer (optional)")
    private String securityAnswer;
}