package com.example.certificate.service.impl;

import com.example.certificate.dto.LoginRequestDto;
import com.example.certificate.dto.LoginResponseDto;
import com.example.certificate.dto.RegisterRequestDto;
import com.example.certificate.dto.RegisterResponseDto;
import com.example.certificate.entity.User;
import com.example.certificate.entity.UserRole;
import com.example.certificate.exception.InvalidStateException;
import com.example.certificate.repository.UserRepository;
import com.example.certificate.security.JwtService;
import com.example.certificate.service.AuthService;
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
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public RegisterResponseDto register(RegisterRequestDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new InvalidStateException("Username already taken: " + dto.getUsername());
        }

        User user = User.builder()
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword()))
                .email(dto.getEmail())
                .role(UserRole.EXPORTER)
                .build();
        userRepository.save(user);

        return RegisterResponseDto.builder()
                .message("Account created successfully. Please sign in.")
                .username(user.getUsername())
                .build();
    }

    @Override
    public LoginResponseDto login(LoginRequestDto dto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword())
        );

        User user = userRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new InvalidStateException("User not found: " + dto.getUsername()));

        return buildResponse(user);
    }

    private LoginResponseDto buildResponse(User user) {
        return LoginResponseDto.builder()
                .token(jwtService.generateToken(user))
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }
}
