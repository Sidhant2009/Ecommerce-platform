package com.ecommerce.auth.service;

import com.ecommerce.auth.dto.*;
import com.ecommerce.auth.entity.User;
import com.ecommerce.auth.repository.RefreshTokenRepository;
import com.ecommerce.auth.repository.UserRepository;
import com.ecommerce.auth.security.JwtTokenProvider;
import com.ecommerce.common.enums.Role;
import com.ecommerce.common.exception.ConflictException;
import com.ecommerce.common.exception.UnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private JwtTokenProvider jwtTokenProvider;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private EmailService emailService;
    @Mock private AuditService auditService;
    @Mock private StringRedisTemplate redisTemplate;
    @Mock private ValueOperations<String, String> valueOperations;
    @Mock private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private AuthService authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .username("testuser")
                .email("test@example.com")
                .password("encodedPassword")
                .firstName("Test")
                .lastName("User")
                .enabled(true)
                .locked(false)
                .emailVerified(true)
                .failedAttempts(0)
                .build();
        testUser.addRole(Role.CUSTOMER);
        // Set ID via reflection since it's generated
        try {
            var idField = testUser.getClass().getSuperclass().getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(testUser, 1L);
        } catch (Exception e) {
            // Ignore in test setup
        }
    }

    @Test
    void register_withNewEmail_shouldSucceed() {
        RegisterRequest request = RegisterRequest.builder()
                .username("newuser")
                .email("new@example.com")
                .password("password123")
                .firstName("New")
                .lastName("User")
                .build();

        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            try {
                var idField = u.getClass().getSuperclass().getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(u, 1L);
            } catch (Exception e) {}
            return u;
        });
        when(jwtTokenProvider.generateAccessToken(any())).thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken(any())).thenReturn("refresh-token");
        when(jwtTokenProvider.getAccessTokenExpiration()).thenReturn(900000L);
        when(refreshTokenRepository.save(any())).thenReturn(null);

        AuthResponse response = authService.register(request);

        assertThat(response).isNotNull();
        assertThat(response.getAccessToken()).isEqualTo("access-token");
        assertThat(response.getRoles()).contains("CUSTOMER");
        verify(emailService).sendVerificationEmail(anyString(), anyString(), anyString());
    }

    @Test
    void register_withExistingEmail_shouldThrowConflict() {
        RegisterRequest request = RegisterRequest.builder()
                .username("testuser")
                .email("existing@example.com")
                .password("password123")
                .build();

        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Email already registered");
    }

    @Test
    void login_withValidCredentials_shouldSucceed() {
        LoginRequest request = LoginRequest.builder()
                .emailOrUsername("test@example.com")
                .password("password123")
                .build();

        when(userRepository.findByEmailOrUsername(anyString(), anyString()))
                .thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
        when(jwtTokenProvider.generateAccessToken(any())).thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken(any())).thenReturn("refresh-token");
        when(jwtTokenProvider.getAccessTokenExpiration()).thenReturn(900000L);
        when(refreshTokenRepository.save(any())).thenReturn(null);

        AuthResponse response = authService.login(request, "127.0.0.1", "TestAgent");

        assertThat(response).isNotNull();
        assertThat(response.getAccessToken()).isEqualTo("access-token");
        verify(auditService).log(eq(1L), eq("LOGIN_SUCCESS"), anyString(), anyString(), anyString(), eq(true));
    }

    @Test
    void login_withInvalidPassword_shouldThrowUnauthorized() {
        LoginRequest request = LoginRequest.builder()
                .emailOrUsername("test@example.com")
                .password("wrongpassword")
                .build();

        when(userRepository.findByEmailOrUsername(anyString(), anyString()))
                .thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrongpassword", "encodedPassword")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        assertThatThrownBy(() -> authService.login(request, "127.0.0.1", "TestAgent"))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void login_withLockedAccount_shouldThrowUnauthorized() {
        testUser.setLocked(true);
        testUser.setLockTime(java.time.LocalDateTime.now());

        LoginRequest request = LoginRequest.builder()
                .emailOrUsername("test@example.com")
                .password("password123")
                .build();

        when(userRepository.findByEmailOrUsername(anyString(), anyString()))
                .thenReturn(Optional.of(testUser));

        assertThatThrownBy(() -> authService.login(request, "127.0.0.1", "TestAgent"))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("locked");
    }
}