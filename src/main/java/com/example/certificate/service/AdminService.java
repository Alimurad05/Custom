package com.example.certificate.service;

import com.example.certificate.dto.AdminUserRequestDto;
import com.example.certificate.dto.AdminUserResponseDto;

import java.util.List;

public interface AdminService {

    List<AdminUserResponseDto> listUsers();

    AdminUserResponseDto createUser(AdminUserRequestDto dto);

    void deleteUser(Long id);
}
