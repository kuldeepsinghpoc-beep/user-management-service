package com.userservice.service;

import com.userservice.dto.*;
import com.userservice.entity.Role;
import com.userservice.entity.User;
import com.userservice.exception.ResourceNotFoundException;
import com.userservice.exception.UserAlreadyExistsException;
import com.userservice.repository.RoleRepository;
import com.userservice.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuditService auditService;

    public UserRegistrationResponse createUser(UserRegistrationRequest request) {
        logger.info("Creating new user with username: {}", request.getUsername());

        // Check if user already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Username already exists: " + request.getUsername());
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already exists: " + request.getEmail());
        }

        // Create new user
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phoneNumber(request.getPhoneNumber())
                .active(true)
                .enabled(true)
                .accountNonExpired(true)
                .credentialsNonExpired(true)
                .emailVerified(false)
                .failedLoginAttempts(0)
                .build();

        // Assign default USER role if roles are being used
        try {
            Role userRole = roleRepository.findByName("USER").orElse(null);
            if (userRole != null) {
                user.addRole(userRole);
            }
        } catch (Exception e) {
            logger.debug("Role assignment skipped: {}", e.getMessage());
        }

        User savedUser = userRepository.save(user);
        
        // Log audit - pass null for userId to avoid circular reference during user creation
        try {
            auditService.logUserAction(null, "USER_CREATED", "User", 
                                      savedUser.getId().toString(), null, convertToJson(savedUser));
        } catch (Exception e) {
            logger.warn("Failed to log audit for user creation: {}", e.getMessage());
        }

        logger.info("User created successfully with ID: {}", savedUser.getId());
        
        return new UserRegistrationResponse(
            "User registered successfully", 
            savedUser.getId(), 
            savedUser.getUsername(), 
            savedUser.getEmail()
        );
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        return convertToUserResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
        return convertToUserResponse(user);
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        Page<User> users = userRepository.findAll(pageable);
        return users.map(this::convertToUserResponse);
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> searchUsers(String searchTerm, Pageable pageable) {
        Page<User> users = userRepository.searchUsers(searchTerm, pageable);
        return users.map(this::convertToUserResponse);
    }

    public UserResponse updateUser(Long userId, UserUpdateRequest request, String currentUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        String oldValues = convertToJson(user);

        // Update fields if provided
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new UserAlreadyExistsException("Email already exists: " + request.getEmail());
            }
            user.setEmail(request.getEmail());
        }

        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }

        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }

        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }

        if (request.getDateOfBirth() != null) {
            user.setDateOfBirth(request.getDateOfBirth());
        }

        User savedUser = userRepository.save(user);

        // Log audit
        auditService.logUserAction(userId, "USER_UPDATED", "User", 
                                  userId.toString(), oldValues, convertToJson(savedUser));

        logger.info("User updated successfully with ID: {}", userId);
        return convertToUserResponse(savedUser);
    }

    public void changePassword(Long userId, PasswordChangeRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        // Verify current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        // Verify new password confirmation
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("New password and confirmation do not match");
        }

        // Update password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Log audit
        auditService.logUserAction(userId, "PASSWORD_CHANGED", "User", 
                                  userId.toString(), null, null);

        logger.info("Password changed successfully for user ID: {}", userId);
    }

    public void deactivateUser(Long userId, Long adminUserId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        user.setActive(false);
        userRepository.save(user);

        // Log audit
        auditService.logUserAction(adminUserId, "USER_DEACTIVATED", "User", 
                                  userId.toString(), null, null);

        logger.info("User deactivated successfully with ID: {}", userId);
    }

    public void activateUser(Long userId, Long adminUserId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        user.setActive(true);
        user.setFailedLoginAttempts(0);
        userRepository.save(user);

        // Log audit
        auditService.logUserAction(adminUserId, "USER_ACTIVATED", "User", 
                                  userId.toString(), null, null);

        logger.info("User activated successfully with ID: {}", userId);
    }

    private UserResponse convertToUserResponse(User user) {
        Set<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .fullName(user.getFullName())
                .phoneNumber(user.getPhoneNumber())
                .dateOfBirth(user.getDateOfBirth())
                .isActive(user.getActive())
                .isEmailVerified(user.getEmailVerified())
                .lastLoginAt(user.getLastLogin())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .roles(roleNames)
                .build();
    }

    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        return convertToUserResponse(user);
    }

    public UserCredentialResponse getUserCredentials(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        return UserCredentialResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .passwordHash(user.getPassword())
                .isActive(user.getActive())
                .isEnabled(user.getActive())
                .isAccountNonExpired(true)
                .isCredentialsNonExpired(true)
                .isAccountNonLocked(user.getFailedLoginAttempts() < 5)
                .isEmailVerified(user.getEmailVerified())
                .failedLoginAttempts(user.getFailedLoginAttempts())
                .build();
    }

    public boolean userExists(String usernameOrEmail) {
        return userRepository.existsByUsername(usernameOrEmail) || 
               userRepository.existsByEmail(usernameOrEmail);
    }

    public void updateLastLogin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        logger.info("Updated last login for user ID: {}", userId);
    }

    public void markEmailAsVerified(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        user.setEmailVerified(true);
        userRepository.save(user);

        logger.info("Marked email as verified for user ID: {}", userId);
    }

    public void updateFailedLoginAttempts(Long userId, int attempts) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        user.setFailedLoginAttempts(attempts);
        
        // Deactivate account if too many failed attempts (simple approach)
        if (attempts >= 5) {
            user.setActive(false);
            logger.warn("Account deactivated due to too many failed login attempts for user ID: {}", userId);
        }
        
        userRepository.save(user);

        logger.info("Updated failed login attempts to {} for user ID: {}", attempts, userId);
    }

    public boolean validateUserCredentials(String username, String password) {
        try {
            User user = userRepository.findByUsername(username).orElse(null);
            if (user == null) {
                logger.debug("User not found for username: {}", username);
                return false;
            }
            
            if (!user.getActive()) {
                logger.debug("User account is inactive: {}", username);
                return false;
            }
            
            boolean isValidPassword = passwordEncoder.matches(password, user.getPassword());
            logger.debug("Password validation result for user {}: {}", username, isValidPassword);
            
            return isValidPassword;
        } catch (Exception e) {
            logger.error("Error validating credentials for username: {}", username, e);
            return false;
        }
    }

    private String convertToJson(User user) {
        // Simple JSON conversion - in production, use ObjectMapper
        return String.format("{\"id\":%d,\"username\":\"%s\",\"email\":\"%s\"}", 
                           user.getId(), user.getUsername(), user.getEmail());
    }
}