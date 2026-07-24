package com.ps.movie.service;

import com.ps.movie.config.JwtTokenProvider;
import com.ps.movie.dto.*;
import com.ps.movie.entity.TheatrePartner;
import com.ps.movie.entity.User;
import com.ps.movie.exception.BadRequestException;
import com.ps.movie.exception.ResourceNotFoundException;
import com.ps.movie.repository.TheatrePartnerRepository;
import com.ps.movie.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TheatrePartnerRepository partnerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new BadRequestException("Phone number already registered");
        }

        User user = User.builder()
                .email(request.getEmail())
                .phone(request.getPhone())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .city(request.getCity())
                .preferredLanguages(request.getPreferredLanguages())
                .build();

        userRepository.save(user);

        String token = tokenProvider.generateToken(user.getId(), user.getEmail(), "ROLE_USER");
        String refreshToken = tokenProvider.generateRefreshToken(user.getId());

        return AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(86400000L)
                .user(mapToUserResponse(user))
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String role = user.getRole() != null ? user.getRole() : "ROLE_USER";
        String token = tokenProvider.generateToken(user.getId(), user.getEmail(), role);
        String refreshToken = tokenProvider.generateRefreshToken(user.getId());

        Map<String, Object> userData = new HashMap<>();
        userData.put("id", user.getId().toString());
        userData.put("email", user.getEmail());
        userData.put("firstName", user.getFirstName());
        userData.put("lastName", user.getLastName());
        userData.put("role", "ROLE_USER");

        return AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(86400000L)
                .user(mapToUserResponse(user))
                .build();
    }

    public AuthResponse loginPartner(LoginRequest request) {
        TheatrePartner partner = partnerRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Partner not found"));

        if (!passwordEncoder.matches(request.getPassword(), partner.getPasswordHash())) {
            throw new BadRequestException("Invalid credentials");
        }

        String token = tokenProvider.generateToken(partner.getId(), partner.getEmail(), "ROLE_PARTNER");

        Map<String, Object> partnerData = new HashMap<>();
        partnerData.put("id", partner.getId().toString());
        partnerData.put("email", partner.getEmail());
        partnerData.put("companyName", partner.getCompanyName());
        partnerData.put("role", "ROLE_PARTNER");

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(86400000L)
                .user(UserResponse.builder()
                        .id(partner.getId().toString())
                        .email(partner.getEmail())
                        .firstName(partner.getContactPerson())
                        .lastName(partner.getCompanyName())
                        .build())
                .build();
    }

    public UserResponse getUserProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return mapToUserResponse(user);
    }

    @Transactional
    public AuthResponse registerPartner(PartnerRegisterRequest request) {
        if (partnerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BadRequestException("Partner email already registered");
        }

        TheatrePartner partner = TheatrePartner.builder()
                .companyName(request.getCompanyName())
                .contactPerson(request.getContactPerson())
                .email(request.getEmail())
                .phone(request.getPhone())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .commissionRate(request.getCommissionRate() != null ? request.getCommissionRate() : new java.math.BigDecimal("10.00"))
                .isVerified(false)
                .isActive(true)
                .build();

        partner = partnerRepository.save(partner);

        String token = tokenProvider.generateToken(partner.getId(), partner.getEmail(), "ROLE_PARTNER");

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(86400000L)
                .user(UserResponse.builder()
                        .id(partner.getId().toString())
                        .email(partner.getEmail())
                        .firstName(partner.getContactPerson())
                        .lastName(partner.getCompanyName())
                        .build())
                .build();
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId().toString())
                .email(user.getEmail())
                .phone(user.getPhone())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .city(user.getCity())
                .preferredLanguages(user.getPreferredLanguages())
                .build();
    }
}
