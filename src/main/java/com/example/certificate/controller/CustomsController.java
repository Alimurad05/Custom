package com.example.certificate.controller;

import com.example.certificate.dto.CertificateDetailsForCustomsDTO;
import com.example.certificate.service.CertificateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customs")
@RequiredArgsConstructor
@Tag(name = "Customs")
public class CustomsController {

    private final CertificateService certificateService;

    @GetMapping("/certificates")
    @PreAuthorize("hasRole('CUSTOMS')")
    @Operation(summary = "List all certificates with product details (CUSTOMS only)")
    public ResponseEntity<List<CertificateDetailsForCustomsDTO>> listCertificates() {
        return ResponseEntity.ok(certificateService.listCertificatesForCustoms());
    }

    @GetMapping("/certificates/{id}")
    @PreAuthorize("hasRole('CUSTOMS')")
    @Operation(summary = "Get certificate details by ID (CUSTOMS only)")
    public ResponseEntity<CertificateDetailsForCustomsDTO> getCertificate(@PathVariable Long id) {
        return ResponseEntity.ok(certificateService.getCertificateForCustomsById(id));
    }

    @PostMapping("/certificates/{id}/verify")
    @PreAuthorize("hasRole('CUSTOMS')")
    @Operation(summary = "Verify a certificate by ID (CUSTOMS only)")
    public ResponseEntity<CertificateDetailsForCustomsDTO> verifyCertificate(@PathVariable Long id) {
        return ResponseEntity.ok(certificateService.verifyCertificateByCustoms(id));
    }
}
