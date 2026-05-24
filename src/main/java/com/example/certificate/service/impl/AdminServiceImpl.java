package com.example.certificate.service.impl;

import com.example.certificate.dto.AdminUserRequestDto;
import com.example.certificate.dto.AdminUserResponseDto;
import com.example.certificate.entity.User;
import com.example.certificate.exception.InvalidStateException;
import com.example.certificate.exception.ResourceNotFoundException;
import com.example.certificate.repository.UserRepository;
import com.example.certificate.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<AdminUserResponseDto> listUsers() {
        return userRepository.findAllByOrderByIdAsc()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public AdminUserResponseDto createUser(AdminUserRequestDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new InvalidStateException("Username already taken: " + dto.getUsername());
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new InvalidStateException("Email already registered: " + dto.getEmail());
        }

        User user = User.builder()
                .email(dto.getEmail())
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(dto.getRole())
                .build();

        return toDto(userRepository.save(user));
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        userRepository.delete(user);
    }

    private AdminUserResponseDto toDto(User user) {
        return AdminUserResponseDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }
}
