package com.ecommerce.userservice.service;


import com.ecommerce.userservice.entity.PasswordResetToken;
import com.ecommerce.userservice.entity.RefreshToken;
import com.ecommerce.userservice.entity.Role;
import com.ecommerce.userservice.entity.User;
import com.ecommerce.userservice.exception.BusinessException;
import com.ecommerce.userservice.exception.ExceptionConstants;
import com.ecommerce.userservice.kafka.UserEventProducer;
import com.ecommerce.userservice.model.*;
import com.ecommerce.userservice.repository.PasswordResetTokenRepository;
import com.ecommerce.userservice.repository.RefreshTokenRepository;
import com.ecommerce.userservice.repository.UserRepository;
import com.ecommerce.userservice.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final UserEventProducer userEventProducer;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();


    @Transactional
    public TokenResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException(ExceptionConstants.USER_ALREADY_EXISTS);
        }

        User user = User.builder()
                .fullName(request.name())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.ROLE_USER)
                .build();

        User savedUser = userRepository.save(user);

        String accessToken = jwtUtil.generateToken(savedUser.getId(), savedUser.getEmail(), savedUser.getRole().name());
        String refreshToken = jwtUtil.generateRefreshToken(savedUser.getEmail());
        saveRefreshToken(savedUser, refreshToken);

        return new TokenResponse(accessToken, refreshToken);
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException(ExceptionConstants.USER_NOT_FOUND));

        String accessToken = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        String refreshToken = jwtUtil.generateRefreshToken(user.getEmail());
        saveRefreshToken(user, refreshToken);

        return new TokenResponse(accessToken, refreshToken);
    }

    @Transactional(readOnly = true)
    public TokenResponse refreshToken(TokenRequest request) {
        String reqRefreshToken = request.refreshToken();

        RefreshToken storedToken = refreshTokenRepository.findByToken(reqRefreshToken)
                .orElseThrow(() -> new BusinessException(ExceptionConstants.INVALID_REFRESH_TOKEN));

        if (storedToken.isRevoked() || storedToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ExceptionConstants.INVALID_REFRESH_TOKEN);
        }

        String newAccessToken = jwtUtil.generateToken(storedToken.getUser().getId(), storedToken.getUser().getEmail(), storedToken.getUser().getRole().name());
        return new TokenResponse(newAccessToken, reqRefreshToken);
    }

    @Transactional
    public void logout(TokenRequest request) {
        RefreshToken storedToken = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new BusinessException(ExceptionConstants.INVALID_REFRESH_TOKEN));

        storedToken.setRevoked(true);
        refreshTokenRepository.save(storedToken);
    }
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException(ExceptionConstants.USER_NOT_FOUND));

        PasswordResetToken passwordResetToken = PasswordResetToken.builder()
                .code(String.valueOf(100000 + SECURE_RANDOM.nextInt(900000)))
                .user(user)
                .expiryDate(LocalDateTime.now().plusMinutes(15))
                .used(false)
                .build();
        PasswordResetToken saved=passwordResetTokenRepository.save(passwordResetToken);
        userEventProducer.publishPasswordResetEvent(saved);
    }
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken passwordResetToken = passwordResetTokenRepository
                .findTopByUserEmailAndCodeAndUsedFalseOrderByExpiryDateDesc(request.email(), request.code())
                .orElseThrow(() -> new BusinessException(ExceptionConstants.INVALID_RESET_CODE));

        if (passwordResetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ExceptionConstants.INVALID_RESET_CODE);
        }

        User user = passwordResetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.password()));
        userRepository.save(user);

        passwordResetToken.setUsed(true);
        passwordResetTokenRepository.save(passwordResetToken);

        refreshTokenRepository.revokeAllByUser(user);
    }

    private void saveRefreshToken(User user, String token) {
        RefreshToken refreshToken = RefreshToken.builder()
                .token(token)
                .user(user)
                .expiryDate(LocalDateTime.now().plus(Duration.ofMillis(jwtUtil.getRefreshExpirationTime())))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);
    }
}
