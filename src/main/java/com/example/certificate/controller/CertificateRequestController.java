package com.example.certificate.controller;

import com.example.certificate.dto.CertificateRequestDto;
import com.example.certificate.dto.CertificateResponseDto;
import com.example.certificate.dto.ProductRequestDto;
import com.example.certificate.dto.RejectRequestDto;
import com.example.certificate.service.CertificateRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/requests")
@RequiredArgsConstructor
@Tag(name = "Certificate Requests", description = "Manage certificate requests")
public class CertificateRequestController {

    private final CertificateRequestService requestService;

    @PostMapping
    @PreAuthorize("hasRole('EXPORTER')")
    @Operation(summary = "Submit a new certificate request (EXPORTER only)")
    public ResponseEntity<CertificateRequestDto> createRequest(
            @Valid @RequestBody ProductRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(requestService.createRequest(dto));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('EXPORTER', 'REVIEWER')")
    @Operation(summary = "Get requests — EXPORTER sees own requests; REVIEWER sees PENDING only")
    public ResponseEntity<List<CertificateRequestDto>> getRequests() {
        return ResponseEntity.ok(requestService.getRequests());
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('REVIEWER')")
    @Operation(summary = "Approve a PENDING request and issue a certificate (REVIEWER only)")
    public ResponseEntity<CertificateResponseDto> approveRequest(@PathVariable Long id) {
        return ResponseEntity.ok(requestService.approveRequest(id));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('REVIEWER')")
    @Operation(summary = "Reject a PENDING request with a reason (REVIEWER only)")
    public ResponseEntity<CertificateRequestDto> rejectRequest(
            @PathVariable Long id,
            @Valid @RequestBody RejectRequestDto dto) {
        return ResponseEntity.ok(requestService.rejectRequest(id, dto.getReason()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('EXPORTER', 'REVIEWER')")
    @Operation(summary = "Delete a PENDING/REJECTED request (EXPORTER: own only)")
    public ResponseEntity<Void> deleteRequest(@PathVariable Long id) {
        requestService.deleteRequest(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @PreAuthorize("hasRole('REVIEWER')")
    @Operation(summary = "Delete all requests and certificates (REVIEWER only)")
    public ResponseEntity<Void> deleteAllRequests() {
        requestService.deleteAllRequests();
        return ResponseEntity.noContent().build();
    }
}
