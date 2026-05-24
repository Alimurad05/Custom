package com.example.certificate.service;

import com.example.certificate.dto.LoginRequestDto;
import com.example.certificate.dto.LoginResponseDto;
import com.example.certificate.dto.RegisterRequestDto;
import com.example.certificate.dto.RegisterResponseDto;

public interface AuthService {

    RegisterResponseDto register(RegisterRequestDto dto);

    LoginResponseDto login(LoginRequestDto dto);
}
