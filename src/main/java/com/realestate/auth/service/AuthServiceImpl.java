package com.realestate.auth.service;

import com.realestate.auth.dto.*;
import com.realestate.auth.entity.User;
import com.realestate.auth.repository.UserRepository;
import com.realestate.common.exception.BadRequestException;
import com.realestate.common.exception.UnauthorizedException;
import com.realestate.common.util.JwtUtil;
import com.realestate.mock.MockKYCService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final MockKYCService mockKYCService;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .role(request.getRole())
                .nationalId(request.getNationalId())
                .address(request.getAddress())
                .city(request.getCity())
                .country(request.getCountry())
                .build();

        // Mock KYC check
        user.setKycStatus(mockKYCService.performKYC(user.getNationalId(), user.getFullName()));

        user = userRepository.save(user);

        String accessToken = jwtUtil.generateToken(user);
        String refreshToken = jwtUtil.generateRefreshToken(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole().name())
                .kycStatus(user.getKycStatus().name())
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        String accessToken = jwtUtil.generateToken(user);
        String refreshToken = jwtUtil.generateRefreshToken(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole().name())
                .kycStatus(user.getKycStatus().name())
                .build();
    }

    @Override
    public AuthResponse refresh(RefreshTokenRequest request) {
        String userEmail = jwtUtil.extractUsername(request.getRefreshToken());
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (!jwtUtil.isTokenValid(request.getRefreshToken(), user)) {
            throw new UnauthorizedException("Invalid or expired refresh token");
        }

        String accessToken = jwtUtil.generateToken(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(request.getRefreshToken())
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole().name())
                .kycStatus(user.getKycStatus().name())
                .build();
    }
}