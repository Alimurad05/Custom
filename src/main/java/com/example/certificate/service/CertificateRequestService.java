package com.example.certificate.service;

import com.example.certificate.dto.CertificateRequestDto;
import com.example.certificate.dto.CertificateResponseDto;
import com.example.certificate.dto.ProductRequestDto;

import java.util.List;

public interface CertificateRequestService {

    CertificateRequestDto createRequest(ProductRequestDto dto);

    List<CertificateRequestDto> getRequests();

    CertificateResponseDto approveRequest(Long id);

    CertificateRequestDto rejectRequest(Long id, String reason);

    void deleteRequest(Long id);

    void deleteAllRequests();
}
