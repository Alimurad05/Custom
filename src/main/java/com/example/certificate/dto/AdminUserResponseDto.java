package com.example.certificate.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminUserResponseDto {

    private Long id;
    private String email;
    private String username;
    private String role;
}
