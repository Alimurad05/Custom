package com.example.certificate.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CertificateResponseDto {

    private Long id;
    private String certificateNumber;
    private String verificationCode;
    private String hash;
    private LocalDateTime issuedAt;
    private LocalDateTime expiresAt;
    private String productName;
    private String hsCode;
    private String originCountry;
    private String manufacturerName;
    private String issuedByUsername;
    private String exporterUsername;
    private String qrCodeUrl;
}
