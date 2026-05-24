package com.example.certificate.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class VerifyResponseDto {

    public enum VerificationStatus { VALID, INVALID, TAMPERED, PENDING_CUSTOMS_VERIFICATION }

    private VerificationStatus status;
    private String certificateNumber;
    private String productName;
    private String hsCode;
    private String originCountry;
    private String manufacturerName;
    private String exporterUsername;
    private String issuedByUsername;
    private LocalDateTime issuedAt;
    private LocalDateTime expiresAt;
}
