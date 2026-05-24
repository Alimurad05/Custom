package com.example.certificate.dto;

import com.example.certificate.entity.RequestStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CertificateRequestDto {

    private Long id;
    private String productName;
    private String hsCode;
    private String originCountry;
    private String manufacturerName;
    private RequestStatus status;
    private String rejectionReason;
    private String exporterUsername;
    private LocalDateTime createdAt;
}
