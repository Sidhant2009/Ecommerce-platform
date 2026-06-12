package com.ecommerce.auth.service;

import com.ecommerce.auth.dto.*;
import com.ecommerce.auth.entity.RefreshToken;
import com.ecommerce.auth.entity.User;
import com.ecommerce.auth.repository.RefreshTokenRepository;
import com.ecommerce.auth.repository.UserRepository;
import com.ecommerce.auth.security.JwtTokenProvider;
import com.ecommerce.common.enums.Role;
import com.ecommerce.common.exception.BadRequestException;
import com.ecommerce.common.exception.ConflictException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.common.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final AuditService auditService;
    private final StringRedisTemplate redisTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.max-failed-attempts:5}")
    private int maxFailedAttempts;

    @Value("${app.lock-duration-minutes:30}")
    private int lockDurationMinutes;

    @Value("${app.verification-token-expiration:86400000}")
    private long verificationTokenExpiration;

    @Value("${app.reset-token-expiration:3600000}")
    private long resetTokenExpiration;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already registered");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Username already taken");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .enabled(false)
                .locked(false)
                .emailVerified(false)
                .verificationToken(UUID.randomUUID().toString())
                .build();
        user.addRole(Role.CUSTOMER);

        user = userRepository.save(user);

        emailService.sendVerificationEmail(user.getEmail(), user.getVerificationToken(), user.getUsername());

        auditService.log(user.getId(), "REGISTER", "User registered: " + user.getUsername(), null, null, true);

        // Auto-generate tokens for convenience (user still needs to verify email)
        String accessToken = jwtTokenProvider.generateAccessToken(user);
        String refreshTokenStr = createRefreshToken(user, null, null);

        return AuthResponse.of(
                accessToken, refreshTokenStr,
                jwtTokenProvider.getAccessTokenExpiration() / 1000,
                user.getId(), user.getUsername(), user.getEmail(),
                user.getRoles().stream().map(Enum::name).collect(Collectors.toSet())
        );
    }

    @Transactional
    public AuthResponse login(LoginRequest request, String ipAddress, String userAgent) {
        User user = userRepository.findByEmailOrUsername(request.getEmailOrUsername(), request.getEmailOrUsername())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        // Check if account is locked
        if (Boolean.TRUE.equals(user.getLocked())) {
            if (user.getLockTime() != null &&
                user.getLockTime().plusMinutes(lockDurationMinutes).isBefore(LocalDateTime.now())) {
                user.resetFailedAttempts();
                userRepository.save(user);
            } else {
                throw new UnauthorizedException("Account is locked. Please try again later.");
            }
        }

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            user.incrementFailedAttempts();
            if (user.getFailedAttempts() >= maxFailedAttempts) {
                user.setLocked(true);
                user.setLockTime(LocalDateTime.now());
                userRepository.save(user);
                emailService.sendAccountLockedEmail(user.getEmail(), user.getUsername(), lockDurationMinutes);
                auditService.log(user.getId(), "ACCOUNT_LOCKED",
                        "Account locked after " + user.getFailedAttempts() + " failed attempts",
                        ipAddress, userAgent, false);
                throw new UnauthorizedException("Account locked due to too many failed login attempts");
            }
            userRepository.save(user);
            auditService.log(user.getId(), "LOGIN_FAILED", "Failed login attempt", ipAddress, userAgent, false);
            throw new UnauthorizedException("Invalid credentials");
        }

        if (Boolean.FALSE.equals(user.getEmailVerified())) {
            throw new UnauthorizedException("Please verify your email before logging in");
        }

        // Successful login
        user.resetFailedAttempts();
        userRepository.save(user);

        String accessToken = jwtTokenProvider.generateAccessToken(user);
        String refreshToken = createRefreshToken(user, request.getDeviceInfo(), ipAddress);

        auditService.log(user.getId(), "LOGIN_SUCCESS", "User logged in", ipAddress, userAgent, true);

        return AuthResponse.of(
                accessToken, refreshToken,
                jwtTokenProvider.getAccessTokenExpiration() / 1000,
                user.getId(), user.getUsername(), user.getEmail(),
                user.getRoles().stream().map(Enum::name).collect(Collectors.toSet())
        );
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (!refreshToken.isValid()) {
            throw new UnauthorizedException("Refresh token is expired or revoked");
        }

        User user = refreshToken.getUser();
        String accessToken = jwtTokenProvider.generateAccessToken(user);

        // Rotate refresh token
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        String newRefreshToken = createRefreshToken(user, refreshToken.getDeviceInfo(), refreshToken.getIpAddress());

        return AuthResponse.of(
                accessToken, newRefreshToken,
                jwtTokenProvider.getAccessTokenExpiration() / 1000,
                user.getId(), user.getUsername(), user.getEmail(),
                user.getRoles().stream().map(Enum::name).collect(Collectors.toSet())
        );
    }

    @Transactional
    public void logout(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                Date expiration = jwtTokenProvider.getExpirationDateFromToken(token);
                long ttl = expiration.getTime() - System.currentTimeMillis();
                if (ttl > 0) {
                    redisTemplate.opsForValue().set("jwt:blacklist:" + token, "1", ttl, TimeUnit.MILLISECONDS);
                }
            } catch (Exception e) {
                log.warn("Failed to blacklist token: {}", e.getMessage());
            }
        }

        // Revoke all refresh tokens for the authenticated user
        Long userId = getCurrentUserId();
        if (userId != null) {
            refreshTokenRepository.revokeAllByUserId(userId);
            auditService.log(userId, "LOGOUT", "User logged out", null, null, true);
        }
    }

    public void verifyEmail(String token) {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new BadRequestException("Invalid verification token"));

        user.setEmailVerified(true);
        user.setEnabled(true);
        user.setVerificationToken(null);
        userRepository.save(user);

        auditService.log(user.getId(), "EMAIL_VERIFIED", "Email verified", null, null, true);
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.getEmail()));

        String resetToken = UUID.randomUUID().toString();
        user.setResetToken(resetToken);
        user.setResetTokenExpiry(LocalDateTime.now().plusSeconds(resetTokenExpiration / 1000));
        userRepository.save(user);

        emailService.sendPasswordResetEmail(user.getEmail(), resetToken, user.getUsername());
        auditService.log(user.getId(), "FORGOT_PASSWORD", "Password reset requested", null, null, true);
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByResetToken(request.getToken())
                .orElseThrow(() -> new BadRequestException("Invalid reset token"));

        if (user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Reset token has expired");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);

        // Revoke all refresh tokens
        refreshTokenRepository.revokeAllByUserId(user.getId());

        auditService.log(user.getId(), "PASSWORD_RESET", "Password reset successfully", null, null, true);
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        refreshTokenRepository.revokeAllByUserId(userId);
        auditService.log(userId, "PASSWORD_CHANGED", "Password changed", null, null, true);
    }

    private String createRefreshToken(User user, String deviceInfo, String ipAddress) {
        String tokenStr = jwtTokenProvider.generateRefreshToken(user);
        RefreshToken refreshToken = RefreshToken.builder()
                .token(tokenStr)
                .user(user)
                .expiryDate(LocalDateTime.now().plusSeconds(jwtTokenProvider.getRefreshTokenExpiration() / 1000))
                .deviceInfo(deviceInfo)
                .ipAddress(ipAddress)
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);
        return tokenStr;
    }

    private Long getCurrentUserId() {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Long userId) {
            return userId;
        }
        return null;
    }
}