package com.example.certificate.controller;

import com.example.certificate.dto.VerifyResponseDto;
import com.example.certificate.service.CertificateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/certificates")
@RequiredArgsConstructor
@Tag(name = "Certificates", description = "Verify and retrieve certificates")
public class CertificateController {

    private final CertificateService certificateService;

    @GetMapping("/verify/{code}")
    @Operation(summary = "Verify a certificate by certificateNumber or verificationCode (public)")
    public ResponseEntity<VerifyResponseDto> verifyCertificate(@PathVariable String code) {
        return ResponseEntity.ok(certificateService.verifyCertificate(code));
    }

    @GetMapping(value = "/{certificateNumber}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    @Operation(summary = "Get QR code image for a certificate (public)")
    public ResponseEntity<byte[]> getQrCode(@PathVariable String certificateNumber) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(certificateService.generateQrCode(certificateNumber));
    }
}
