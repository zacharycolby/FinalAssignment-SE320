package com.digitaltherapy.service;

import com.digitaltherapy.dto.AuthDtos.*;
import com.digitaltherapy.entity.User;
import com.digitaltherapy.repository.UserRepository;
import com.digitaltherapy.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already in use");
        }

        User user = User.builder()
            .username(request.getUsername())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .build();

        user = userRepository.save(user);

        String token = jwtUtils.generateToken(user.getUsername());
        String refresh = jwtUtils.generateRefreshToken(user.getUsername());
        return new AuthResponse(token, refresh, user.getId(), user.getUsername(), user.getEmail());
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        User user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtUtils.generateToken(user.getUsername());
        String refresh = jwtUtils.generateRefreshToken(user.getUsername());
        return new AuthResponse(token, refresh, user.getId(), user.getUsername(), user.getEmail());
    }

    public AuthResponse refresh(RefreshRequest request) {
        String username = jwtUtils.getUsernameFromToken(request.getRefreshToken());
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtUtils.generateToken(user.getUsername());
        String refresh = jwtUtils.generateRefreshToken(user.getUsername());
        return new AuthResponse(token, refresh, user.getId(), user.getUsername(), user.getEmail());
    }
}
