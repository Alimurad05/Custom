package com.example.certificate.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class CertificateDetailsForCustomsDTO {

    private Long id;
    private String certificateNumber;
    private LocalDateTime issueDate;
    private String status;
    private String exporterUsername;
    private String issuedByUsername;
    private boolean verified;
    private String verifiedByUsername;
    private LocalDateTime verifiedAt;
    private List<ProductSummaryDTO> products;

    @Data
    @Builder
    public static class ProductSummaryDTO {
        private String productName;
        private String hsCode;
        private String originCountry;
        private String manufacturerName;
    }
}
