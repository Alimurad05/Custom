package com.example.certificate.service.impl;

import com.example.certificate.dto.CertificateDetailsForCustomsDTO;
import com.example.certificate.dto.CertificateDetailsForCustomsDTO.ProductSummaryDTO;
import com.example.certificate.dto.VerifyResponseDto;
import com.example.certificate.dto.VerifyResponseDto.VerificationStatus;
import com.example.certificate.entity.Certificate;
import com.example.certificate.entity.Product;
import com.example.certificate.entity.User;
import com.example.certificate.exception.InvalidStateException;
import com.example.certificate.exception.ResourceNotFoundException;
import com.example.certificate.repository.CertificateRepository;
import com.example.certificate.repository.UserRepository;
import com.example.certificate.service.CertificateService;

import java.util.List;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CertificateServiceImpl implements CertificateService {

    private final CertificateRepository certificateRepository;
    private final UserRepository userRepository;

    @Value("${app.base-url}")
    private String baseUrl;

    @Override
    @Transactional(readOnly = true)
    public VerifyResponseDto verifyCertificate(String code) {
        Certificate cert = certificateRepository.findByCertificateNumber(code)
                .or(() -> certificateRepository.findByVerificationCode(code))
                .orElse(null);

        if (cert == null) {
            return VerifyResponseDto.builder().status(VerificationStatus.INVALID).build();
        }

        if (!cert.isVerified()) {
            return VerifyResponseDto.builder()
                    .status(VerificationStatus.PENDING_CUSTOMS_VERIFICATION)
                    .certificateNumber(cert.getCertificateNumber())
                    .build();
        }

        Product p = cert.getRequest().getProduct();
        String recomputed = computeHash(
                cert.getCertificateNumber(),
                p.getName(),
                p.getHsCode(),
                p.getOriginCountry(),
                p.getManufacturerName(),
                cert.getIssuedAt().toString()
        );

        if (!recomputed.equals(cert.getHash())) {
            return VerifyResponseDto.builder()
                    .status(VerificationStatus.TAMPERED)
                    .certificateNumber(cert.getCertificateNumber())
                    .build();
        }

        return VerifyResponseDto.builder()
                .status(VerificationStatus.VALID)
                .certificateNumber(cert.getCertificateNumber())
                .productName(p.getName())
                .hsCode(p.getHsCode())
                .originCountry(p.getOriginCountry())
                .manufacturerName(p.getManufacturerName())
                .exporterUsername(cert.getRequest().getExporter().getUsername())
                .issuedByUsername(cert.getIssuedBy().getUsername())
                .issuedAt(cert.getIssuedAt())
                .expiresAt(cert.getExpiresAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generateQrCode(String certificateNumber) {
        certificateRepository.findByCertificateNumber(certificateNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Certificate not found: " + certificateNumber));

        String verifyUrl = baseUrl + "/certificates/verify/" + certificateNumber;
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(verifyUrl, BarcodeFormat.QR_CODE, 300, 300);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return out.toByteArray();
        } catch (WriterException | IOException e) {
            throw new RuntimeException("Failed to generate QR code", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public CertificateDetailsForCustomsDTO getCertificateForCustoms(String certificateNumber) {
        Certificate cert = certificateRepository.findByCertificateNumberWithDetails(certificateNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Certificate not found: " + certificateNumber));
        return toCustomsDto(cert);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CertificateDetailsForCustomsDTO> listCertificatesForCustoms() {
        return certificateRepository.findAllWithDetails()
                .stream()
                .map(this::toCustomsDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CertificateDetailsForCustomsDTO getCertificateForCustomsById(Long id) {
        Certificate cert = certificateRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Certificate not found: " + id));
        return toCustomsDto(cert);
    }

    @Override
    @Transactional
    public CertificateDetailsForCustomsDTO verifyCertificateByCustoms(Long id) {
        Certificate cert = certificateRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Certificate not found: " + id));

        if (cert.isVerified()) {
            throw new InvalidStateException("Certificate has already been verified by customs.");
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User customs = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));

        cert.setVerified(true);
        cert.setVerifiedBy(customs);
        cert.setVerifiedAt(LocalDateTime.now());
        certificateRepository.save(cert);

        return toCustomsDto(cert);
    }

    private CertificateDetailsForCustomsDTO toCustomsDto(Certificate cert) {
        Product p = cert.getRequest().getProduct();
        ProductSummaryDTO product = ProductSummaryDTO.builder()
                .productName(p.getName())
                .hsCode(p.getHsCode())
                .originCountry(p.getOriginCountry())
                .manufacturerName(p.getManufacturerName())
                .build();

        return CertificateDetailsForCustomsDTO.builder()
                .id(cert.getId())
                .certificateNumber(cert.getCertificateNumber())
                .issueDate(cert.getIssuedAt())
                .status(cert.getRequest().getStatus().name())
                .exporterUsername(cert.getRequest().getExporter().getUsername())
                .issuedByUsername(cert.getIssuedBy().getUsername())
                .verified(cert.isVerified())
                .verifiedByUsername(cert.getVerifiedBy() != null ? cert.getVerifiedBy().getUsername() : null)
                .verifiedAt(cert.getVerifiedAt())
                .products(List.of(product))
                .build();
    }

    private String computeHash(String... parts) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String data = String.join("|", parts);
            byte[] bytes = digest.digest(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
