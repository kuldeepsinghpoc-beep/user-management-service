package com.userservice.service;

import com.userservice.dto.UserRegistrationRequest;
import com.userservice.dto.UserRegistrationResponse;
import com.userservice.entity.User;
import com.userservice.repository.UserRepository;
import com.userservice.repository.RoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
class UserServiceTest {

    @Autowired
    private UserService userService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private RoleRepository roleRepository;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @MockBean
    private AuditService auditService;

    private UserRegistrationRequest testRequest;
    private User testUser;

    @BeforeEach
    void setUp() {
        testRequest = UserRegistrationRequest.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password123")
                .firstName("Test")
                .lastName("User")
                .phoneNumber("1234567890")
                .build();

        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .firstName("Test")
                .lastName("User")
                .password("encodedPassword")
                .phoneNumber("1234567890")
                .active(true)
                .enabled(true)
                .accountNonExpired(true)
                .credentialsNonExpired(true)
                .emailVerified(false)
                .failedLoginAttempts(0)
                .build();
    }

    @Test
    void createUser_ShouldReturnUserRegistrationResponse_WhenValidRequest() {
        // Arrange
        when(userRepository.existsByUsername(testRequest.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(testRequest.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(testRequest.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        doNothing().when(auditService).logUserAction(anyLong(), anyString(), anyString(), anyString(), any(), anyString());

        // Act
        UserRegistrationResponse response = userService.createUser(testRequest);

        // Assert
        assertNotNull(response);
        assertEquals("User registered successfully", response.getMessage());
        assertEquals(1L, response.getUserId());
        assertEquals("testuser", response.getUsername());
        assertEquals("test@example.com", response.getEmail());

        verify(userRepository).existsByUsername("testuser");
        verify(userRepository).existsByEmail("test@example.com");
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_ShouldThrowException_WhenUsernameExists() {
        // Arrange
        when(userRepository.existsByUsername(testRequest.getUsername())).thenReturn(true);

        // Act & Assert
        assertThrows(Exception.class, () -> userService.createUser(testRequest));
        
        verify(userRepository).existsByUsername("testuser");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUser_ShouldThrowException_WhenEmailExists() {
        // Arrange
        when(userRepository.existsByUsername(testRequest.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(testRequest.getEmail())).thenReturn(true);

        // Act & Assert
        assertThrows(Exception.class, () -> userService.createUser(testRequest));
        
        verify(userRepository).existsByUsername("testuser");
        verify(userRepository).existsByEmail("test@example.com");
        verify(userRepository, never()).save(any(User.class));
    }
}