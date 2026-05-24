package com.example.certificate.service;

import com.example.certificate.dto.CertificateDetailsForCustomsDTO;
import com.example.certificate.dto.VerifyResponseDto;

import java.util.List;

public interface CertificateService {

    VerifyResponseDto verifyCertificate(String certificateNumber);

    byte[] generateQrCode(String certificateNumber);

    CertificateDetailsForCustomsDTO getCertificateForCustoms(String certificateNumber);

    List<CertificateDetailsForCustomsDTO> listCertificatesForCustoms();

    CertificateDetailsForCustomsDTO getCertificateForCustomsById(Long id);

    CertificateDetailsForCustomsDTO verifyCertificateByCustoms(Long id);
}
