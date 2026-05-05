package com.stitchsync.domain.auth.service;

import com.stitchsync.common.enums.Role;
import com.stitchsync.common.exception.BusinessException;
import com.stitchsync.common.exception.DuplicateResourceException;
import com.stitchsync.common.exception.ResourceNotFoundException;
import com.stitchsync.domain.auth.dto.AuthResponse;
import com.stitchsync.domain.auth.dto.LoginRequest;
import com.stitchsync.domain.auth.dto.RegisterRequest;
import com.stitchsync.domain.user.entity.RefreshToken;
import com.stitchsync.domain.user.entity.User;
import com.stitchsync.domain.user.repository.RefreshTokenRepository;
import com.stitchsync.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.refresh-token-expiry}")
    private long refreshTokenExpiry;

    // ═══════════════════════════════════════
    // REGISTER
    // ═══════════════════════════════════════
    @Transactional
    public AuthResponse register(RegisterRequest request) {

        // Check email uniqueness
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException(
                    "Email already registered: " + request.email());
        }

        // Check phone uniqueness if provided
        if (request.phone() != null &&
                userRepository.existsByPhone(request.phone())) {
            throw new DuplicateResourceException(
                    "Phone number already registered: " + request.phone());
        }

        // Create user
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.CUSTOMER);
        user.setIsActive(true);

        userRepository.save(user);
        log.info("New user registered: {}", user.getEmail());

        // Generate tokens
        String accessToken = jwtService.generateAccessToken(user);
        String refreshTokenValue = createRefreshToken(user);

        return buildAuthResponse(user, accessToken, refreshTokenValue);
    }

    // ═══════════════════════════════════════
    // LOGIN
    // ═══════════════════════════════════════
    @Transactional
    public AuthResponse login(LoginRequest request) {

        // This throws BadCredentialsException if wrong
        // Spring Security handles it — GlobalExceptionHandler returns 401
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found: " + request.email()));

        // Revoke all existing refresh tokens — single session
        refreshTokenRepository.revokeAllUserTokens(user.getId());

        // Generate fresh tokens
        String accessToken = jwtService.generateAccessToken(user);
        String refreshTokenValue = createRefreshToken(user);

        log.info("User logged in: {}", user.getEmail());
        return buildAuthResponse(user, accessToken, refreshTokenValue);
    }

    // ═══════════════════════════════════════
    // REFRESH TOKEN
    // ═══════════════════════════════════════
    @Transactional
    public AuthResponse refreshToken(String refreshTokenValue) {

        RefreshToken refreshToken = refreshTokenRepository
                .findByToken(refreshTokenValue)
                .orElseThrow(() -> new BusinessException(
                        "Invalid refresh token"));

        if (!refreshToken.isValid()) {
            throw new BusinessException(
                    "Refresh token is expired or revoked");
        }

        User user = refreshToken.getUser();

        // Rotate — revoke old, issue new
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        String newAccessToken = jwtService.generateAccessToken(user);
        String newRefreshTokenValue = createRefreshToken(user);

        return buildAuthResponse(user, newAccessToken, newRefreshTokenValue);
    }

    // ═══════════════════════════════════════
    // LOGOUT
    // ═══════════════════════════════════════
    @Transactional
    public void logout(Long userId) {
        refreshTokenRepository.revokeAllUserTokens(userId);
        log.info("User logged out, tokens revoked for userId: {}", userId);
    }

    // ═══════════════════════════════════════
    // Private helpers
    // ═══════════════════════════════════════
    private String createRefreshToken(User user) {
        String tokenValue = jwtService.generateRefreshTokenValue();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(tokenValue);
        refreshToken.setExpiresAt(
                LocalDateTime.now().plusSeconds(refreshTokenExpiry / 1000));
        refreshToken.setRevoked(false);

        refreshTokenRepository.save(refreshToken);
        return tokenValue;
    }

    private AuthResponse buildAuthResponse(User user,
                                           String accessToken,
                                           String refreshToken) {
        return new AuthResponse(
                accessToken,
                refreshToken,
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}