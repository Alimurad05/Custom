package com.example.certificate.service.impl;

import com.example.certificate.dto.CertificateRequestDto;
import com.example.certificate.dto.CertificateResponseDto;
import com.example.certificate.dto.ProductRequestDto;
import com.example.certificate.entity.*;
import com.example.certificate.exception.InvalidStateException;
import com.example.certificate.exception.ResourceNotFoundException;
import com.example.certificate.mapper.CertificateMapper;
import com.example.certificate.mapper.CertificateRequestMapper;
import com.example.certificate.mapper.ProductMapper;
import com.example.certificate.repository.*;
import com.example.certificate.service.AuditLogService;
import com.example.certificate.service.CertificateRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CertificateRequestServiceImpl implements CertificateRequestService {

    private final ProductRepository productRepository;
    private final CertificateRequestRepository requestRepository;
    private final CertificateRepository certificateRepository;
    private final UserRepository userRepository;
    private final ProductMapper productMapper;
    private final CertificateRequestMapper requestMapper;
    private final CertificateMapper certificateMapper;
    private final AuditLogService auditLogService;

    @Value("${app.base-url}")
    private String baseUrl;

    // ── helpers ────────────────────────────────────────────────────────────────

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }

    private UserRole currentRole() {
        return currentUser().getRole();
    }

    // ── createRequest (EXPORTER only) ──────────────────────────────────────────

    @Override
    @Transactional
    public CertificateRequestDto createRequest(ProductRequestDto dto) {
        User exporter = currentUser();
        // Role guard enforced by @PreAuthorize; double-check here for defence-in-depth
        if (exporter.getRole() != UserRole.EXPORTER) {
            throw new AccessDeniedException("Only EXPORTER accounts can submit requests");
        }

        Product product = productMapper.toEntity(dto);
        productRepository.save(product);

        CertificateRequest request = CertificateRequest.builder()
                .product(product)
                .exporter(exporter)
                .status(RequestStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();
        requestRepository.save(request);

        auditLogService.log(exporter, "CREATED", request, "Request submitted by exporter");
        return requestMapper.toDto(request);
    }

    // ── getRequests ────────────────────────────────────────────────────────────
    // EXPORTER → own requests only
    // REVIEWER → PENDING requests only

    @Override
    @Transactional(readOnly = true)
    public List<CertificateRequestDto> getRequests() {
        User user = currentUser();
        return switch (user.getRole()) {
            case EXPORTER -> requestRepository.findByExporter(user)
                    .stream().map(requestMapper::toDto).collect(Collectors.toList());
            case REVIEWER -> requestRepository.findByStatus(RequestStatus.PENDING)
                    .stream().map(requestMapper::toDto).collect(Collectors.toList());
            default -> throw new AccessDeniedException("Access denied");
        };
    }

    // ── approveRequest (REVIEWER only) ─────────────────────────────────────────

    @Override
    @Transactional
    public CertificateResponseDto approveRequest(Long id) {
        User reviewer = currentUser();

        CertificateRequest request = requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found: " + id));

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new InvalidStateException(
                    "Request is already " + request.getStatus() + ". Only PENDING requests can be approved.");
        }

        request.setStatus(RequestStatus.APPROVED);
        requestRepository.save(request);

        Certificate certificate = buildCertificate(request, reviewer);
        certificateRepository.save(certificate);

        auditLogService.log(reviewer, "APPROVED", request,
                "Certificate issued: " + certificate.getCertificateNumber());

        CertificateResponseDto response = certificateMapper.toDto(certificate);
        response.setQrCodeUrl(baseUrl + "/certificates/" + certificate.getCertificateNumber() + "/qr");
        return response;
    }

    // ── rejectRequest (REVIEWER only) ──────────────────────────────────────────

    @Override
    @Transactional
    public CertificateRequestDto rejectRequest(Long id, String reason) {
        User reviewer = currentUser();

        CertificateRequest request = requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found: " + id));

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new InvalidStateException(
                    "Request is already " + request.getStatus() + ". Only PENDING requests can be rejected.");
        }

        request.setStatus(RequestStatus.REJECTED);
        request.setRejectionReason(reason);
        requestRepository.save(request);

        auditLogService.log(reviewer, "REJECTED", request, "Reason: " + reason);
        return requestMapper.toDto(request);
    }

    // ── deleteRequest (EXPORTER — own PENDING/REJECTED only) ───────────────────

    @Override
    @Transactional
    public void deleteRequest(Long id) {
        User user = currentUser();

        CertificateRequest request;
        if (user.getRole() == UserRole.EXPORTER) {
            request = requestRepository.findByIdAndExporter(id, user)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Request not found or does not belong to you: " + id));
        } else {
            request = requestRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Request not found: " + id));
        }

        if (request.getStatus() == RequestStatus.APPROVED) {
            throw new InvalidStateException("Cannot delete an APPROVED request. The certificate has already been issued.");
        }

        certificateRepository.findByRequest(request).ifPresent(certificateRepository::delete);
        requestRepository.delete(request);
    }

    // ── deleteAllRequests (REVIEWER only) ──────────────────────────────────────

    @Override
    @Transactional
    public void deleteAllRequests() {
        certificateRepository.deleteAll();
        requestRepository.deleteAll();
    }

    // ── private helpers ────────────────────────────────────────────────────────

    private Certificate buildCertificate(CertificateRequest request, User issuedBy) {
        Product p = request.getProduct();
        LocalDateTime issuedAt = LocalDateTime.now();
        String certNumber = generateCertificateNumber();
        String verificationCode = UUID.randomUUID().toString();
        String hash = computeHash(certNumber, p.getName(), p.getHsCode(),
                p.getOriginCountry(), p.getManufacturerName(), issuedAt.toString());

        return Certificate.builder()
                .request(request)
                .issuedBy(issuedBy)
                .certificateNumber(certNumber)
                .verificationCode(verificationCode)
                .hash(hash)
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plusYears(1))
                .verified(false)
                .build();
    }

    private String generateCertificateNumber() {
        int year = LocalDateTime.now().getYear();
        int seq = new Random().nextInt(100000);
        return String.format("AZ-%d-%05d", year, seq);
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
